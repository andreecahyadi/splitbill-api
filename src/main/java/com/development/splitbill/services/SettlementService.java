package com.development.splitbill.services;

import com.development.splitbill.models.TransactionDto;
import com.development.splitbill.models.*;
import com.development.splitbill.entities.*;
import com.development.splitbill.repositories.*;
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
public class SettlementService {
    private final ExpenseRepository expenseRepository;
    private final BillGroupRepository billGroupRepository;
    private final ParticipantRepository participantRepository;
    private final ServiceChargeCalculator serviceChargeCalculator;

    @Transactional
    public SettlementResponse getSettlement(String groupId) {
        BillGroup group = billGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found: " + groupId));
        List<Participant> participants = participantRepository.findByBillGroup_Id(groupId);
        List<Expense> expenses = expenseRepository.findByBillGroupId(groupId);

        BigDecimal totalExpenses = BigDecimal.ZERO;
        for (Expense expense : expenses) {
            totalExpenses = totalExpenses.add(expense.getAmount());
        }
        List<ParticipantSummaryDto> summaries = new ArrayList<>();
        List<Balance> balances  = new ArrayList<>();

        for (Participant p : participants) {
            BigDecimal paid = BigDecimal.ZERO;
            BigDecimal owed = BigDecimal.ZERO;

            for (Expense expense : expenses) {
                if (expense.getPaidBy().getId().equals(p.getId())) {
                    paid = paid.add(expense.getAmount());
                }

                for (ExpenseSplit split : expense.getSplits()) {
                    if (split.getParticipant().getId().equals(p.getId())) {
                        owed = owed.add(split.getSplitAmount());
                    }
                }
            }

            BigDecimal net = paid.subtract(owed);

            summaries.add(ParticipantSummaryDto.builder()
                    .name(p.getName())
                    .totalPaid(paid.setScale(2, RoundingMode.HALF_EVEN))
                    .totalOwed(owed.setScale(2, RoundingMode.HALF_EVEN))
                    .netBalance(net.setScale(2, RoundingMode.HALF_EVEN))
                    .build());

            balances.add(new Balance(p.getId(), p.getName(), net));
        }

        List<CategoryTotalDto> categoryTotal = new ArrayList<>();

        for (Expense expense : expenses) {
            String category = expense.getCategory() != null ? expense.getCategory().name() : "OTHERS";

            boolean found = false;
            for (CategoryTotalDto entry : categoryTotal) {
                if (entry.getCategory().equals(category)) {
                    entry.setAmount(entry.getAmount().add(expense.getAmount()));
                    found = true;
                    break;
                }
            }

            if (!found) {
                categoryTotal.add(CategoryTotalDto.builder()
                        .category(category)
                        .amount(expense.getAmount())
                        .build());
            }
        }

        List<TransactionDto> transactions = optimizeSettlements(balances);

        return SettlementResponse.builder()
                .groupId(groupId)
                .groupName(group.getName())
                .totalExpenses(totalExpenses.setScale(2, RoundingMode.HALF_EVEN))
                .serviceChargePct(serviceChargeCalculator.getServiceChargePct())
                .serviceChargeAmount(serviceChargeCalculator.calculateServiceChargeAmount(totalExpenses))
                .summaries(summaries)
                .transactions(transactions)
                .categoryTotal(categoryTotal)
                .build();
    }

    public List<TransactionDto> optimizeSettlements(List<Balance> allBalances) {
        List<TransactionDto> result = new ArrayList<>();
        List<Balance> debtors = new ArrayList<>();
        List<Balance> creditors = new ArrayList<>();

        for (Balance b : allBalances) {
            BigDecimal net = b.amount.setScale(2, RoundingMode.HALF_EVEN);

            if (net.compareTo(BigDecimal.ZERO) < 0) {
                debtors.add(new Balance(b.id, b.name, net.negate()));
            } else if (net.compareTo(BigDecimal.ZERO) > 0) {
                creditors.add(new Balance(b.id, b.name, net));
            }
        }

        debtors.sort((a, b) -> b.amount.compareTo(a.amount));
        creditors.sort((a, b) -> b.amount.compareTo(a.amount));

        int i = 0, j = 0;
        while (i < debtors.size() && j < creditors.size()) {
            Balance debtor   = debtors.get(i);
            Balance creditor = creditors.get(j);

            BigDecimal payment = debtor.amount.min(creditor.amount);

            result.add(TransactionDto.builder()
                    .from(debtor.name)
                    .to(creditor.name)
                    .amount(payment.setScale(2, RoundingMode.HALF_EVEN))
                    .build());

            debtor.amount   = debtor.amount.subtract(payment);
            creditor.amount = creditor.amount.subtract(payment);

            if (debtor.amount.compareTo(BigDecimal.ZERO) == 0)   i++;
            if (creditor.amount.compareTo(BigDecimal.ZERO) == 0) j++;
        }
        return result;
    }

    public static class Balance {
        final String id;
        final String name;
        BigDecimal amount;

        public Balance(String id, String name, BigDecimal amount) {
            this.id = id;
            this.name = name;
            this.amount = amount;
        }
    }
}
