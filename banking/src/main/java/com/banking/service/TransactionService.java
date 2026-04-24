package com.banking.service;

import com.banking.enums.AccountType;
import com.banking.enums.TransactionType;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.pattern.builder.TransactionBuilder;
import com.banking.pattern.strategy.PercentageFeeStrategy;
import com.banking.pattern.strategy.PremiumFeeStrategy;
import com.banking.pattern.strategy.StandardFeeStrategy;
import com.banking.pattern.strategy.TransactionFeeStrategy;
import com.banking.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountService accountService;

    @Transactional
    public void deposit(Long accountId, BigDecimal amount) {
        deposit(accountId, amount, "DEPOSIT", "DEP" + System.currentTimeMillis());
    }

    /**
     * Credit an account with a custom description (e.g. loan disbursement).
     */
    @Transactional
    public void deposit(Long accountId, BigDecimal amount, String description, String referenceNumber) {
        Account account = accountService.getAccountById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(amount));
        accountService.saveAccount(account);

        Transaction transaction = new TransactionBuilder()
                .account(account)
                .type(TransactionType.CREDIT)
                .amount(amount)
                .description(description != null ? description : "DEPOSIT")
                .referenceNumber(referenceNumber != null ? referenceNumber : "DEP" + System.currentTimeMillis())
                .timestamp(LocalDateTime.now())
                .build();

        transactionRepository.save(transaction);
    }

    @Transactional
    public void withdraw(Long accountId, BigDecimal amount) {
        Account account = accountService.getAccountById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds");
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountService.saveAccount(account);

        Transaction transaction = new TransactionBuilder()
                .account(account)
                .type(TransactionType.DEBIT)
                .amount(amount)
                .description("WITHDRAWAL")
                .referenceNumber("WDR" + System.currentTimeMillis())
                .timestamp(LocalDateTime.now())
                .build();

        transactionRepository.save(transaction);
    }

    @Transactional
    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        Account fromAccount = accountService.getAccountById(fromAccountId)
                .orElseThrow(() -> new RuntimeException("Source account not found"));
        Account toAccount = accountService.getAccountById(toAccountId)
                .orElseThrow(() -> new RuntimeException("Destination account not found"));

        BigDecimal fee = calculateFee(fromAccount, amount);
        BigDecimal totalDebit = amount.add(fee);

        if (fromAccount.getBalance().compareTo(totalDebit) < 0) {
            throw new RuntimeException("Insufficient funds (including transfer fee of $" + fee + ")");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(totalDebit));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accountService.saveAccount(fromAccount);
        accountService.saveAccount(toAccount);

        String ref = "TRF" + System.currentTimeMillis();
        String feePolicy = resolveStrategyName(fromAccount.getAccountType());

        Transaction debitTx = new TransactionBuilder()
                .account(fromAccount)
                .type(TransactionType.DEBIT)
                .amount(amount)
                .description("TRANSFER to " + toAccount.getAccountNumber() + " (" + feePolicy + ")")
                .referenceNumber(ref)
                .timestamp(LocalDateTime.now())
                .build();

        Transaction creditTx = new TransactionBuilder()
                .account(toAccount)
                .type(TransactionType.CREDIT)
                .amount(amount)
                .description("TRANSFER from " + fromAccount.getAccountNumber())
                .referenceNumber(ref)
                .timestamp(LocalDateTime.now())
                .build();

        transactionRepository.save(debitTx);
        transactionRepository.save(creditTx);

        if (fee.compareTo(BigDecimal.ZERO) > 0) {
            Transaction feeTx = new TransactionBuilder()
                    .account(fromAccount)
                    .type(TransactionType.DEBIT)
                    .amount(fee)
                    .description("TRANSFER FEE (" + feePolicy + ")")
                    .referenceNumber(ref + "-FEE")
                    .timestamp(LocalDateTime.now())
                    .build();
            transactionRepository.save(feeTx);
        }
    }

    public List<Transaction> getTransactionsForAccount(Long accountId) {
        return transactionRepository.findByAccount_AccountIdOrderByTimestampDesc(accountId);
    }

    private BigDecimal calculateFee(Account account, BigDecimal amount) {
        TransactionFeeStrategy strategy = resolveStrategy(account.getAccountType());
        return strategy.calculateFee(amount).setScale(2, RoundingMode.HALF_UP);
    }

    private TransactionFeeStrategy resolveStrategy(AccountType accountType) {
        if (accountType == null) {
            return new StandardFeeStrategy();
        }
        return switch (accountType) {
            case CURRENT -> new PremiumFeeStrategy();
            case FIXED_DEPOSIT, RECURRING_DEPOSIT -> new PercentageFeeStrategy(new BigDecimal("1.0"));
            case SAVINGS -> new StandardFeeStrategy();
        };
    }

    private String resolveStrategyName(AccountType accountType) {
        if (accountType == null) {
            return "StandardFeeStrategy";
        }
        return switch (accountType) {
            case CURRENT -> "PremiumFeeStrategy";
            case FIXED_DEPOSIT, RECURRING_DEPOSIT -> "PercentageFeeStrategy(1%)";
            case SAVINGS -> "StandardFeeStrategy";
        };
    }
}