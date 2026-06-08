package com.development.splitbill.services;

import com.development.splitbill.entities.BillGroup;
import com.development.splitbill.entities.Expense;
import com.development.splitbill.entities.ExpenseSplit;
import com.development.splitbill.entities.Participant;
import com.development.splitbill.models.ExpenseDto;
import com.development.splitbill.models.ExpenseRequest;
import com.development.splitbill.models.ExpenseSplitDto;
import com.development.splitbill.models.ExpenseSplitRequest;
import com.development.splitbill.repositories.BillGroupRepository;
import com.development.splitbill.repositories.ExpenseRepository;
import com.development.splitbill.repositories.ExpenseSplitRepository;
import com.development.splitbill.repositories.ParticipantRepository;
import com.development.splitbill.utils.enums.AuditAction;
import com.development.splitbill.utils.exceptions.definitions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository expenseSplitRepository;
    private final ParticipantRepository participantRepository;
    private final BillGroupRepository billGroupRepository;
    private final BillGroupService billGroupService;
    private final AuditTrailService auditTrailService;

    @Transactional
    public ExpenseDto addExpense(String groupId, ExpenseRequest request) {
        BillGroup group = billGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found: " + groupId));

        Participant payer = participantRepository.findById(request.getPaidByParticipantId())
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found: " + request.getPaidByParticipantId()));

        if (!payer.getBillGroup().getId().equals(groupId)) {
            throw new IllegalArgumentException("Participant does not belong to this group");
        }

        Expense expense = Expense.builder()
                .billGroup(group)
                .paidBy(payer)
                .amount(request.getAmount().setScale(2, RoundingMode.HALF_EVEN))
                .description(request.getDescription())
                .category(request.getCategory())
                .splitType(request.getSplitType())
                .build();
        expense = expenseRepository.save(expense);

        List<Participant> allParticipants = participantRepository.findByBillGroup_Id(groupId);
        List<ExpenseSplit> splits = calculateSplits(expense, allParticipants, request);
        expenseSplitRepository.saveAll(splits);
        expense.setSplits(splits);

        auditTrailService.log("EXPENSE", expense.getId(), AuditAction.CREATE,
                String.format("Added expense with total of %s paid by %s (Method: %s split)", request.getAmount(), payer.getName(), request.getSplitType()));

        return mapToResponse(expense);
    }

    private List<ExpenseSplit> calculateSplits(Expense expense, List<Participant> participants, ExpenseRequest request) {
        return switch (request.getSplitType()) {
            case EQUAL -> equalSplit(expense, participants);
            case EXACT -> exactSplit(expense, request.getSplits());
            case PERCENTAGE -> percentageSplit(expense, request.getSplits());
        };
    }

    private List<ExpenseSplit> equalSplit(Expense expense, List<Participant> participants) {
        int count = participants.size();
        BigDecimal base = expense.getAmount().divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_EVEN);
        BigDecimal remainder = expense.getAmount().subtract(base.multiply(BigDecimal.valueOf(count)));

        List<ExpenseSplit> splits = new ArrayList<>();
        for (int i = 0; i < participants.size(); i++) {
            BigDecimal splitAmount = (i == 0) ? base.add(remainder) : base;
            splits.add(buildSplit(expense, participants.get(i), splitAmount));
        }
        return splits;
    }

    private List<ExpenseSplit> exactSplit(Expense expense, List<ExpenseSplitRequest> splitReqs) {
        if (splitReqs == null || splitReqs.isEmpty()) {
            throw new IllegalArgumentException("Split details are required.");
        }

        BigDecimal total = splitReqs.stream()
                .map(ExpenseSplitRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_EVEN);

        if (total.compareTo(expense.getAmount()) != 0) {
            throw new IllegalArgumentException(
                    "Sum of exact amounts (" + total + ") must equal expense amount (" + expense.getAmount() + ")");
        }

        return splitReqs.stream().map(splitRequest -> {
            Participant p = participantRepository.findById(splitRequest.getParticipantId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Participant not found: " + splitRequest.getParticipantId()));
            return buildSplit(expense, p, splitRequest.getAmount().setScale(2, RoundingMode.HALF_EVEN));
        }).toList();
    }

    private List<ExpenseSplit> percentageSplit(Expense expense, List<ExpenseSplitRequest> splitReqs) {
        if (splitReqs == null || splitReqs.isEmpty()) {
            throw new IllegalArgumentException("Split details are required.");
        }

        BigDecimal totalPct = splitReqs.stream()
                .map(ExpenseSplitRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalPct.compareTo(BigDecimal.valueOf(100)) != 0) {
            throw new IllegalArgumentException("Percentages must sum to 100, got: " + totalPct);
        }

        List<ExpenseSplit> splits = new ArrayList<>();
        BigDecimal distributed = BigDecimal.ZERO;

        for (int i = 0; i < splitReqs.size(); i++) {
            ExpenseSplitRequest splitRequest = splitReqs.get(i);
            Participant p = participantRepository.findById(splitRequest.getParticipantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Participant not found: " + splitRequest.getParticipantId()));

            BigDecimal amount;
            if (i == splitReqs.size() - 1) {
                amount = expense.getAmount().subtract(distributed);
            } else {
                amount = expense.getAmount()
                        .multiply(splitRequest.getAmount())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_EVEN);
                distributed = distributed.add(amount);
            }

            splits.add(buildSplit(expense, p, amount));
        }
        return splits;
    }

    private ExpenseSplit buildSplit(Expense expense, Participant participant, BigDecimal amount) {
        return ExpenseSplit.builder()
                .expense(expense)
                .participant(participant)
                .splitAmount(amount)
                .build();
    }

    @Transactional
    public List<ExpenseDto> getExpenses(String groupId) {
        BillGroup group = billGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found: " + groupId));
        return expenseRepository.findByBillGroupId(group.getId()).stream()
                .map(this::mapToResponse)
                .toList();
    }

    private ExpenseDto mapToResponse(Expense expense) {
        List<ExpenseSplitDto> splitDetails = expense.getSplits().stream()
                .map(s -> ExpenseSplitDto.builder()
                        .participantName(s.getParticipant().getName())
                        .amount(s.getSplitAmount())
                        .build())
                .toList();

        return ExpenseDto.builder()
                .id(expense.getId())
                .paidBy(expense.getPaidBy().getName())
                .amount(expense.getAmount())
                .description(expense.getDescription())
                .category(expense.getCategory())
                .splitType(expense.getSplitType())
                .splits(splitDetails)
                .createdAt(expense.getCreatedAt())
                .build();
    }
}
