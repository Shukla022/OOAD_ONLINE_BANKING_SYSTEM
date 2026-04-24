package com.banking.controller;

import com.banking.model.User;
import com.banking.service.LoanRequestService;
import com.banking.service.UserService;
import com.banking.enums.UserRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private UserService userService;
    @Autowired private LoanRequestService loanRequestService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userService.getTotalUsers());
        model.addAttribute("totalCustomers", userService.getTotalCustomers());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String viewUsers(Model model) {
        List<User> customers = userService.findByRole(UserRole.CUSTOMER);
        model.addAttribute("customers", customers != null ? customers : Collections.emptyList());
        return "admin/users";
    }

    @GetMapping("/loans")
    public String loanApprovals(Model model) {
        model.addAttribute("pendingLoans", loanRequestService.listPendingForAdmin());
        return "admin/loans";
    }

    @PostMapping("/loans/{id}/approve")
    public String approveLoan(@PathVariable("id") Long id, RedirectAttributes ra) {
        try {
            loanRequestService.approve(id);
            ra.addFlashAttribute("success", "Loan approved and amount credited to the customer account.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage() != null ? e.getMessage() : "Could not approve loan.");
        }
        return "redirect:/admin/loans";
    }

    @PostMapping("/loans/{id}/reject")
    public String rejectLoan(@PathVariable("id") Long id, RedirectAttributes ra) {
        try {
            loanRequestService.reject(id);
            ra.addFlashAttribute("success", "Loan request rejected.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage() != null ? e.getMessage() : "Could not reject loan.");
        }
        return "redirect:/admin/loans";
    }
}
