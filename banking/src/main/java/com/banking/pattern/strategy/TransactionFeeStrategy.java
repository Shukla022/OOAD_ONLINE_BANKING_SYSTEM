package com.banking.pattern.strategy;

import java.math.BigDecimal;

public interface TransactionFeeStrategy { //DIP
    BigDecimal calculateFee(BigDecimal amount);
}
