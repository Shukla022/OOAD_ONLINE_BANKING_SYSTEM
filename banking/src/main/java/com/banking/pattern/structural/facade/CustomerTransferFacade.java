package com.banking.pattern.structural.facade;

import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.service.AccountService;
import com.banking.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/**
 * Facade pattern: exposes one simplified operation for the customer transfer use case
 * while coordinating account lookup, ownership validation, and transfer execution.
 */
//facade : simple interface comples system
@Component
public class CustomerTransferFacade {
//SRP+DIP principle
    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    public void transferByAccountNumber(Customer customer,
                                        Long fromAccountId,
                                        String toAccountNumber,
                                        BigDecimal amount) {
        List<Account> owned = accountService.getAccountsByCustomer(customer.getUserId());
        if (owned == null || owned.stream().noneMatch(a -> fromAccountId.equals(a.getAccountId()))) {
            throw new RuntimeException("You can only transfer from your own accounts.");
        }

        String destination = toAccountNumber == null ? "" : toAccountNumber.trim();
        if (destination.isEmpty()) {
            throw new RuntimeException("Enter the recipient account number (e.g. SAV17789916078071).");
        }

        Account toAccount = accountService.getAccountByNumber(destination)
                .or(() -> accountService.getAccountByNumber(destination.toUpperCase(Locale.ROOT)))
                .orElseThrow(() -> new RuntimeException(
                        "No account found with that number. Use the full account number as shown on the dashboard."));

        if (toAccount.getAccountId().equals(fromAccountId)) {
            throw new RuntimeException("Choose a different destination than the source account.");
        }

        transactionService.transfer(fromAccountId, toAccount.getAccountId(), amount);
    }
}
