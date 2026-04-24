package com.banking.pattern.factory;

import com.banking.enums.AccountType;
import com.banking.model.Account;
import com.banking.model.Customer;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class AccountFactory {

    // Atomic counter ensures unique account numbers even within same millisecond
    private static final AtomicLong counter = new AtomicLong(1);
//srp principle
    public Account createAccount(AccountType type, Customer customer, double initialBalance) {
        Account account = new Account();
        account.setAccountType(type);
        account.setCustomer(customer);
        account.setBalance(BigDecimal.valueOf(initialBalance));
        account.setAccountNumber(generateAccountNumber(type));
        return account;
    }

//ocp principle
    private String generateAccountNumber(AccountType type) {
        String prefix = switch (type) {
            case SAVINGS -> "SAV";
            case CURRENT -> "CUR";
            case FIXED_DEPOSIT -> "FD";
            case RECURRING_DEPOSIT -> "RD";
        };
        // Use counter instead of timestamp to guarantee uniqueness
        return prefix + System.currentTimeMillis() + counter.getAndIncrement();
    }
}