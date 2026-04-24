package com.banking.pattern.strategy;

import java.math.BigDecimal;

public class PremiumFeeStrategy implements TransactionFeeStrategy {
    @Override
    public BigDecimal calculateFee(BigDecimal amount) {
        return BigDecimal.ZERO; //OCP No fee for premium accounts
    }
}
