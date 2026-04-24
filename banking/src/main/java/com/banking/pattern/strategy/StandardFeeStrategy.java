package com.banking.pattern.strategy;

import java.math.BigDecimal;

public class StandardFeeStrategy implements TransactionFeeStrategy {
    @Override
    public BigDecimal calculateFee(BigDecimal amount) {
        return new BigDecimal("1.50"); //SRP// Fixed $1.50 fee
    }
}
