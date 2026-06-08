package com.development.splitbill.service;

import com.development.splitbill.models.TransactionDto;
import com.development.splitbill.services.BillGroupService;
import com.development.splitbill.services.ServiceChargeCalculator;
import com.development.splitbill.services.SettlementService;
import com.development.splitbill.repositories.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SettlementServiceTest {

    @Mock private BillGroupService billGroupService;
    @Mock private ExpenseRepository expenseRepository;
    @Mock private ParticipantRepository participantRepository;
    @Mock private ServiceChargeCalculator serviceChargeCalculator;

    @InjectMocks
    private SettlementService settlementService;

    private static final String JACK_ID = "uuid-jack";
    private static final String ROSE_ID = "uuid-rose";
    private static final String HAROLD_ID = "uuid-harold";

    private SettlementService.Balance balance(String id, String name, String amount) {
        return new SettlementService.Balance(id, name, new BigDecimal(amount));
    }

    @Test
    @DisplayName("3 participants: Harold owes Jack and Rose → 2 transactions")
    void testOptimize_ThreePeople_ProducesOptimalTransactions() {
        List<SettlementService.Balance> balances = new ArrayList<>();
        balances.add(balance(JACK_ID, "Jack", "40.00"));
        balances.add(balance(ROSE_ID, "Rose", "10.00"));
        balances.add(balance(HAROLD_ID, "Harold", "-50.00"));

        List<TransactionDto> transactions = settlementService.optimizeSettlements(balances);

        assertEquals(2, transactions.size(), "Should produce exactly 2 transactions (not 3)");

        BigDecimal totalSettled = BigDecimal.ZERO;
        for (TransactionDto tx : transactions) {
            totalSettled = totalSettled.add(tx.getAmount());
        }
        assertEquals(new BigDecimal("50.00"), totalSettled, "Total settled must equal total debt");

        for (TransactionDto tx : transactions) {
            assertEquals("Harold", tx.getFrom(), "All payments should come from Harold");
        }
    }

    @Test
    @DisplayName("2 participants: Jack paid for Rose → 1 transaction")
    void testOptimize_TwoPeople_OneTransaction() {
        List<SettlementService.Balance> balances = new ArrayList<>();
        balances.add(balance(JACK_ID, "Jack", "50.00"));
        balances.add(balance(ROSE_ID,   "Rose",   "-50.00"));

        List<TransactionDto> transactions = settlementService.optimizeSettlements(balances);

        assertEquals(1, transactions.size());
        assertEquals("Rose", transactions.get(0).getFrom());
        assertEquals("Jack", transactions.get(0).getTo());
        assertEquals(new BigDecimal("50.00"), transactions.get(0).getAmount());
    }

    @Test
    @DisplayName("Total settled equals total debt")
    void testOptimize_TotalSettledEqualsTotalDebt() {
        List<SettlementService.Balance> balances = new ArrayList<>();
        balances.add(balance(JACK_ID, "Jack", "30.00"));
        balances.add(balance(ROSE_ID, "Rose", "20.00"));
        balances.add(balance(HAROLD_ID, "Harold", "-50.00"));

        List<TransactionDto> transactions = settlementService.optimizeSettlements(balances);

        BigDecimal totalSettled = BigDecimal.ZERO;
        for (TransactionDto tx : transactions) {
            totalSettled = totalSettled.add(tx.getAmount());
        }

        assertEquals(new BigDecimal("50.00"), totalSettled);
    }

}