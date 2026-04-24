package com.banking.config;

import com.banking.model.*;
import com.banking.pattern.factory.AccountFactory;
import com.banking.pattern.prototype.RecurringTransferPrototype;
import com.banking.pattern.singleton.BankConfigManager;
import com.banking.pattern.builder.TransactionBuilder;
import com.banking.repository.*;
import com.banking.enums.TransactionType;
import com.banking.enums.AccountType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private AccountRepository accountRepository;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AccountFactory accountFactory;

    @Override
    public void run(String... args) {

        // ── Singleton: Bank Config ─────────────────────────────────────────────
        BankConfigManager config = BankConfigManager.getInstance();
        config.setProperty("bank.name", "NexaBank");
        config.setProperty("bank.ifsc", "NEXA0001234");
        config.setProperty("bank.min.balance.savings", "1000");
        config.setProperty("bank.min.balance.current", "5000");

        // ── Admin ──────────────────────────────────────────────────────────────
        Admin admin = new Admin(
                "Admin User",
                "admin@nexabank.com",
                passwordEncoder.encode("admin123")
        );
        userRepository.save(admin);

        // ── Customers ──────────────────────────────────────────────────────────
        Customer c1 = new Customer(
                "Arjun Mehta",
                "arjun@customer.com",
                passwordEncoder.encode("cust123"),
                "12 MG Road, Bangalore",
                "9876543210"
        );
        Customer c2 = new Customer(
                "Sneha Nair",
                "sneha@customer.com",
                passwordEncoder.encode("cust123"),
                "45 HSR Layout, Bangalore",
                "9876543211"
        );
        Customer c3 = new Customer(
                "Vikram Rao",
                "vikram@customer.com",
                passwordEncoder.encode("cust123"),
                "78 Koramangala, Bangalore",
                "9876543212"
        );
        customerRepository.save(c1);
        customerRepository.save(c2);
        customerRepository.save(c3);

        // ── Factory: Accounts ──────────────────────────────────────────────────
        Account savingsArjun = accountFactory.createAccount(AccountType.SAVINGS,       c1, 214800.00);
        accountRepository.save(savingsArjun);

        Account currentSneha = accountFactory.createAccount(AccountType.CURRENT,       c2, 98450.00);
        accountRepository.save(currentSneha);

        Account fdVikram     = accountFactory.createAccount(AccountType.FIXED_DEPOSIT, c3, 500000.00);
        accountRepository.save(fdVikram);

        Account savingsSneha = accountFactory.createAccount(AccountType.SAVINGS,       c2, 62300.00);
        accountRepository.save(savingsSneha);

        // ── Builder: Transactions ──────────────────────────────────────────────

        // Salary credit → Arjun
        Transaction t1 = new TransactionBuilder()
                .account(savingsArjun)
                .type(TransactionType.CREDIT)
                .amount(85000.00)
                .description("Salary Credit - Tech Corp")
                .referenceNumber("NEFT" + System.currentTimeMillis())
                .timestamp(LocalDateTime.now().minusHours(2))
                .build();
        transactionRepository.save(t1);
        savingsArjun.setBalance(savingsArjun.getBalance().add(BigDecimal.valueOf(85000.00)));

        // Transfer: Sneha → Arjun via IMPS
        Transaction t2 = new TransactionBuilder()
                .account(currentSneha)                                          // ← debit from Sneha's CURRENT account
                .type(TransactionType.DEBIT)
                .amount(12500.00)
                .description("Transfer to Arjun Mehta")
                .referenceNumber("IMPS" + System.currentTimeMillis())
                .timestamp(LocalDateTime.now().minusHours(3))
                .build();
        transactionRepository.save(t2);
        currentSneha.setBalance(currentSneha.getBalance().subtract(BigDecimal.valueOf(12500.00)));  // ← fixed: was updating wrong account

        Transaction t3 = new TransactionBuilder()
                .account(savingsArjun)
                .type(TransactionType.CREDIT)
                .amount(12500.00)
                .description("Received from Sneha Nair")
                .referenceNumber(t2.getReferenceNumber())
                .timestamp(LocalDateTime.now().minusHours(3))
                .build();
        transactionRepository.save(t3);
        savingsArjun.setBalance(savingsArjun.getBalance().add(BigDecimal.valueOf(12500.00)));

        // Interest credit → Arjun savings
        Transaction t4 = new TransactionBuilder()
                .account(savingsArjun)
                .type(TransactionType.CREDIT)
                .amount(1340.00)
                .description("Quarterly Interest - Savings A/C")
                .referenceNumber("INT" + System.currentTimeMillis())
                .timestamp(LocalDateTime.now().minusDays(1))
                .build();
        transactionRepository.save(t4);
        savingsArjun.setBalance(savingsArjun.getBalance().add(BigDecimal.valueOf(1340.00)));

        // ── Prototype: Recurring EMI Transfer ─────────────────────────────────
        RecurringTransferPrototype emiTemplate = new RecurringTransferPrototype(
                savingsArjun,
                4200.00,
                "Home Loan EMI - HDFC",
                "NACH"
        );

        // Clone and execute 3 past EMI installments
        for (int i = 3; i >= 1; i--) {
            RecurringTransferPrototype emiClone = emiTemplate.clone();
            Transaction emiTx = new TransactionBuilder()
                    .account(emiClone.getSourceAccount())
                    .type(TransactionType.DEBIT)
                    .amount(emiClone.getAmount())
                    .description(emiClone.getDescription() + " (Month " + i + ")")
                    .referenceNumber(emiClone.getMode() + System.currentTimeMillis() + i)
                    .timestamp(LocalDateTime.now().minusMonths(i))
                    .build();
            transactionRepository.save(emiTx);
            savingsArjun.setBalance(savingsArjun.getBalance().subtract(emiClone.getAmount()));
        }

        // ── Persist updated balances ───────────────────────────────────────────
        accountRepository.save(savingsArjun);
        accountRepository.save(currentSneha);

        // ── Demo Credentials Summary ───────────────────────────────────────────
        System.out.println("\n============================================");
        System.out.println("  NEXABANK - ONLINE BANKING MANAGEMENT SYSTEM");
        System.out.println("============================================");
        System.out.println("  Admin    :  admin@nexabank.com  / admin123");
        System.out.println("  Customer :  arjun@customer.com / cust123");
        System.out.println("  Customer :  sneha@customer.com / cust123");
        System.out.println("  Customer :  vikram@customer.com / cust123");
        System.out.println("--------------------------------------------");
        System.out.println("  Bank     :  " + config.getProperty("bank.name"));
        System.out.println("  IFSC     :  " + config.getProperty("bank.ifsc"));
        System.out.println("============================================\n");
    }
}