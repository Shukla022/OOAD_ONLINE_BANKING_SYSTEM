package com.banking.pattern.observer;

import com.banking.model.Transaction;

public interface TransactionObserver {
    void update(Transaction transaction);
}
