package com.development.splitbill.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class SettlementResponse {
    private String groupId;
    private String groupName;
    @JsonProperty("total_expenses")
    private BigDecimal totalExpenses;
    @JsonProperty("service_charge_pct")
    private int serviceChargePct;
    @JsonProperty("service_charge_amount")
    private BigDecimal serviceChargeAmount;
    private List<ParticipantSummaryDto> summaries;
    private List<TransactionDto> transactions;
    private List<CategoryTotalDto> categoryTotal;
}
