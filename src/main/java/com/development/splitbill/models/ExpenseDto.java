package com.development.splitbill.models;

import com.development.splitbill.utils.enums.ExpenseCategory;
import com.development.splitbill.utils.enums.SplitType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ExpenseDto {
    private String id;
    private String paidBy;
    private BigDecimal amount;
    private String description;
    private ExpenseCategory category;
    private SplitType splitType;
    private List<ExpenseSplitDto> splits;
    private LocalDateTime createdAt;
}
