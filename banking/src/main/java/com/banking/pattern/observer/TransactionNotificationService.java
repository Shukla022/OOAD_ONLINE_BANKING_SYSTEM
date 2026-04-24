package com.banking.pattern.observer;

import com.banking.model.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
//dip
@Service
public class TransactionNotificationService {
    private List<TransactionObserver> observers = new ArrayList<>();

    @Autowired
    public TransactionNotificationService(CustomerNotificationObserver customerObserver) {
        observers.add(customerObserver);
    }
//ocp
    public void addObserver(TransactionObserver observer) {
        observers.add(observer);
    }

    public void notifyObservers(Transaction transaction) {
        for (TransactionObserver observer : observers) {
            observer.update(transaction);
        }
    }
}
