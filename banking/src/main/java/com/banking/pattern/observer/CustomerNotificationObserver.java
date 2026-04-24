package com.banking.pattern.observer;

import com.banking.model.Transaction;
import org.springframework.stereotype.Service;

@Service
public class CustomerNotificationObserver implements TransactionObserver {

    @Override
    public void update(Transaction transaction) {
        String accountNumber = transaction.getAccount() != null
                ? transaction.getAccount().getAccountNumber()
                : "Unknown";

        System.out.println("Notification: Customer notified about transaction of "
                + transaction.getAmount()
                + " on account " + accountNumber);
    }
}