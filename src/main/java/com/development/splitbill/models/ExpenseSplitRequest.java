package com.development.splitbill.models;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ExpenseSplitRequest {
    @NotBlank(message = "Participant Id is required")
    private String participantId;

    @NotNull
    @DecimalMin(value = "0.01", message = "Amount must be more than 0")
    private BigDecimal amount;
}
