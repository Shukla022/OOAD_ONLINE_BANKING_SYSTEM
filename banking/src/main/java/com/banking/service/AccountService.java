package com.banking.service;

import com.banking.enums.AccountType;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    public Account createAccount(Customer customer, AccountType accountType) {  // ← String → AccountType
        String accountNumber = "ACCT" + System.currentTimeMillis();
        Account account = new Account(accountNumber, accountType, customer);    // ← now matches constructor
        return accountRepository.save(account);
    }

    public List<Account> getAccountsByCustomer(Long customerId) {
        return accountRepository.findByCustomer_UserId(customerId);
    }

    public Optional<Account> getAccountById(Long accountId) {
        return accountRepository.findById(accountId);
    }

    public Optional<Account> getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    public Account saveAccount(Account account) {
        return accountRepository.save(account);
    }
}