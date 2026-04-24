package com.banking.pattern.builder;

import com.banking.enums.TransactionType;
import com.banking.model.Account;
import com.banking.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//SRP
public class TransactionBuilder {

    private Account account;
    private TransactionType type;
    private BigDecimal amount;
    private String description;
    private String referenceNumber;
    private LocalDateTime timestamp;

    public TransactionBuilder account(Account account) {
        this.account = account;
        return this;
    }

    public TransactionBuilder type(TransactionType type) {
        this.type = type;
        return this;
    }

    // For double literals like .amount(85000.00)
    public TransactionBuilder amount(double amount) {
        this.amount = BigDecimal.valueOf(amount);
        return this;
    }

    // For BigDecimal values like .amount(emiClone.getAmount())
    public TransactionBuilder amount(BigDecimal amount) {
        this.amount = amount;
        return this;
    }

    public TransactionBuilder description(String description) {
        this.description = description;
        return this;
    }

    public TransactionBuilder referenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
        return this;
    }

    public TransactionBuilder timestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
        return this;
    }
//FINAL OBJECT
    public Transaction build() {
        Transaction t = new Transaction();
        t.setAccount(account);
        t.setType(type);
        t.setAmount(amount);
        t.setDescription(description);
        t.setReferenceNumber(referenceNumber);
        t.setTimestamp(timestamp != null ? timestamp : LocalDateTime.now());
        return t;
    }
}