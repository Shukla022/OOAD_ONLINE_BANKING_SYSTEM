package com.banking.controller;

import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.enums.AccountType;
import com.banking.pattern.structural.facade.CustomerTransferFacade;
import com.banking.service.AccountService;
import com.banking.service.LoanRequestService;
import com.banking.service.TransactionService;
import com.banking.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    @Autowired private UserService userService;
    @Autowired private AccountService accountService;
    @Autowired private TransactionService transactionService;
    @Autowired private LoanRequestService loanRequestService;
    @Autowired private CustomerTransferFacade customerTransferFacade;

    private Customer getLoggedInCustomer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userService.findCustomerByEmail(auth.getName()).orElse(null);
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "redirect:/auth/login";
        }
        List<Account> accounts = accountService.getAccountsByCustomer(customer.getUserId());
        model.addAttribute("accounts", accounts != null ? accounts : Collections.emptyList());
        model.addAttribute("customer", customer);
        model.addAttribute("activeNav", "dashboard");
        return "customer/dashboard";
    }

    /** Avoid 404/whitelabel when users bookmark or refresh the POST URL. */
    @GetMapping("/account/create")
    public String createAccountGet() {
        return "redirect:/customer/dashboard";
    }

    @PostMapping("/account/create")
    public String createAccount(@RequestParam String accountType, RedirectAttributes ra) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "redirect:/auth/login";
        }
        try {
            AccountType type = AccountType.valueOf(accountType.toUpperCase());
            accountService.createAccount(customer, type);
            ra.addFlashAttribute("success", "Account created successfully.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", "Invalid account type: " + accountType);
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage() != null ? e.getMessage() : "Could not create account.");
        }
        return "redirect:/customer/dashboard";
    }

    @GetMapping("/transfer")
    public String transferPage(Model model) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "redirect:/auth/login";
        }
        List<Account> accounts = accountService.getAccountsByCustomer(customer.getUserId());
        model.addAttribute("accounts", accounts != null ? accounts : Collections.emptyList());
        model.addAttribute("activeNav", "transfer");
        return "customer/transfer";
    }

    @PostMapping("/transfer")
    public String transferFunds(@RequestParam Long fromAccountId,
                                @RequestParam("toAccountNumber") String toAccountNumber,
                                @RequestParam BigDecimal amount,
                                RedirectAttributes ra) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "redirect:/auth/login";
        }
        try {
            customerTransferFacade.transferByAccountNumber(customer, fromAccountId, toAccountNumber, amount);
            ra.addFlashAttribute("success", "Transfer successful.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/customer/transfer";
    }

    @GetMapping("/history")
    public String historyPage(@RequestParam(required = false) Long accountId, Model model) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "redirect:/auth/login";
        }
        List<Account> accounts = accountService.getAccountsByCustomer(customer.getUserId());
        if (accounts == null) {
            accounts = Collections.emptyList();
        }
        model.addAttribute("accounts", accounts);
        model.addAttribute("selectedAccountId", accountId);
        if (accountId != null && accounts.stream().anyMatch(a -> accountId.equals(a.getAccountId()))) {
            model.addAttribute("transactions", transactionService.getTransactionsForAccount(accountId));
        } else {
            model.addAttribute("transactions", null);
        }
        model.addAttribute("activeNav", "history");
        return "customer/history";
    }

    @GetMapping("/loan")
    public String loanPage(Model model) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "redirect:/auth/login";
        }
        List<Account> accounts = accountService.getAccountsByCustomer(customer.getUserId());
        model.addAttribute("accounts", accounts != null ? accounts : Collections.emptyList());
        model.addAttribute("loans", loanRequestService.listForCustomer(customer.getUserId()));
        model.addAttribute("activeNav", "loan");
        return "customer/loan-request";
    }

    @PostMapping("/loan")
    public String submitLoan(@RequestParam Long accountId,
                               @RequestParam BigDecimal amount,
                               @RequestParam String purpose,
                               @RequestParam int durationMonths,
                               RedirectAttributes ra) {
        Customer customer = getLoggedInCustomer();
        if (customer == null) {
            return "redirect:/auth/login";
        }
        try {
            loanRequestService.submit(customer, accountId, amount, purpose, durationMonths);
            ra.addFlashAttribute("success", "Loan request submitted. An administrator will review it.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage() != null ? e.getMessage() : "Could not submit loan request.");
        }
        return "redirect:/customer/loan";
    }
}
