package com.banking.service;

import com.banking.enums.LoanStatus;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.LoanRequest;
import com.banking.repository.AccountRepository;
import com.banking.repository.LoanRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LoanRequestService {

    @Autowired
    private LoanRequestRepository loanRequestRepository;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionService transactionService;

    public List<LoanRequest> listForCustomer(Long customerUserId) {
        return loanRequestRepository.findByCustomer_UserIdOrderByRequestedAtDesc(customerUserId);
    }

    public List<LoanRequest> listPendingForAdmin() {
        return loanRequestRepository.findByStatusOrderByRequestedAtDesc(LoanStatus.PENDING);
    }

    @Transactional
    public void submit(Customer customer, Long accountId, BigDecimal amount, String purpose, int durationMonths) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Loan amount must be greater than zero.");
        }
        if (purpose == null || purpose.isBlank()) {
            throw new IllegalArgumentException("Please describe the purpose of the loan.");
        }
        if (durationMonths < 1 || durationMonths > 360) {
            throw new IllegalArgumentException("Duration must be between 1 and 360 months.");
        }
        var owned = accountService.getAccountsByCustomer(customer.getUserId());
        if (owned == null || owned.stream().noneMatch(a -> accountId.equals(a.getAccountId()))) {
            throw new IllegalArgumentException("You can only request a loan for your own account.");
        }
        Account account = accountRepository.getReferenceById(accountId);
        LoanRequest lr = new LoanRequest();
        lr.setCustomer(customer);
        lr.setAccount(account);
        lr.setAmount(amount);
        lr.setPurpose(purpose.trim());
        lr.setDurationMonths(durationMonths);
        lr.setStatus(LoanStatus.PENDING);
        loanRequestRepository.save(lr);
    }

    @Transactional
    public void approve(Long loanRequestId) {
        LoanRequest lr = loanRequestRepository.findById(loanRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Loan request not found."));
        if (lr.getStatus() != LoanStatus.PENDING) {
            throw new IllegalStateException("Only pending requests can be approved.");
        }
        lr.setStatus(LoanStatus.APPROVED);
        String ref = "LOAN" + lr.getId() + "-" + System.currentTimeMillis();
        transactionService.deposit(
                lr.getAccount().getAccountId(),
                lr.getAmount(),
                "Loan approved — " + lr.getPurpose(),
                ref
        );
    }

    @Transactional
    public void reject(Long loanRequestId) {
        LoanRequest lr = loanRequestRepository.findById(loanRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Loan request not found."));
        if (lr.getStatus() != LoanStatus.PENDING) {
            throw new IllegalStateException("Only pending requests can be rejected.");
        }
        lr.setStatus(LoanStatus.REJECTED);
    }
}
