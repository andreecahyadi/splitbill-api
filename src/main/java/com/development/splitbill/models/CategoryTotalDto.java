package com.development.splitbill.models;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CategoryTotalDto {
    private String category;
    private BigDecimal amount;
}
