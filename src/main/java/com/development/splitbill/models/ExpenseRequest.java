package com.development.splitbill.models;

import com.development.splitbill.utils.enums.ExpenseCategory;
import com.development.splitbill.utils.enums.SplitType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class ExpenseRequest {

    @NotBlank(message = "Payer participant Id is required")
    private String paidByParticipantId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be more than 0")
    private BigDecimal amount;

    private String description;

    private ExpenseCategory category;

    @NotNull(message = "Split type is required")
    private SplitType splitType;

    private List<ExpenseSplitRequest> splits;
}
