package com.banking.pattern.prototype;

import com.banking.model.Account;
import java.math.BigDecimal;

public class RecurringTransferPrototype implements Cloneable {

    private Account sourceAccount;
    private BigDecimal amount;
    private String description;
    private String mode;

    public RecurringTransferPrototype(Account sourceAccount, double amount,
                                      String description, String mode) {
        this.sourceAccount = sourceAccount;
        this.amount = BigDecimal.valueOf(amount);
        this.description = description;
        this.mode = mode;
    }

    @Override
    public RecurringTransferPrototype clone() {
        try {
            return (RecurringTransferPrototype) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone failed", e);
        }
    }

    public Account getSourceAccount() { return sourceAccount; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public String getMode() { return mode; }
}