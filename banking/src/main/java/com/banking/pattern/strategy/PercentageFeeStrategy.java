package com.banking.pattern.strategy;

import java.math.BigDecimal;

public class PercentageFeeStrategy implements TransactionFeeStrategy {
    private BigDecimal percentage;

    public PercentageFeeStrategy(BigDecimal percentage) {
        this.percentage = percentage;
    }

    @Override
    public BigDecimal calculateFee(BigDecimal amount) {
        return amount.multiply(percentage).divide(new BigDecimal("100"));
    }
}
