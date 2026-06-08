package com.development.splitbill.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ServiceChargeCalculator {

    @Value("${github.username}")
    private String githubUsername;

    public int getServiceChargePct() {
        int sum = githubUsername.toLowerCase().chars().sum();
        return sum % 10;
    }

    public BigDecimal calculateServiceChargeAmount(BigDecimal totalExpenses) {
        int pct = getServiceChargePct();
        return totalExpenses
                .multiply(BigDecimal.valueOf(pct))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_EVEN);
    }
}
