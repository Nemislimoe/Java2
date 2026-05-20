package com.wallet.controller;

import com.wallet.service.AccountService;
import com.wallet.service.TransactionService;
import com.wallet.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final UserService userService;
    private final AccountService accountService;
    private final TransactionService transactionService;

    public AdminController(UserService us, AccountService as, TransactionService ts) {
        this.userService = us; this.accountService = as; this.transactionService = ts;
    }

    @GetMapping
    public String adminPanel(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("accounts", accountService.findAll());
        model.addAttribute("totalUsers", userService.countAll());
        model.addAttribute("totalAccounts", accountService.countAll());
        model.addAttribute("totalTransactions", transactionService.countAll());
        return "admin/panel";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @PostMapping("/users/{id}/block")
    public String blockUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.blockUser(id);
        ra.addFlashAttribute("success", "Користувача заблоковано");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/unblock")
    public String unblockUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.unblockUser(id);
        ra.addFlashAttribute("success", "Користувача розблоковано");
        return "redirect:/admin/users";
    }

    @GetMapping("/accounts")
    public String accounts(Model model) {
        model.addAttribute("accounts", accountService.findAll());
        return "admin/accounts";
    }

    @PostMapping("/accounts/{id}/block")
    public String blockAccount(@PathVariable Long id, RedirectAttributes ra) {
        accountService.blockAccount(id);
        ra.addFlashAttribute("success", "Рахунок заблоковано");
        return "redirect:/admin/accounts";
    }

    @PostMapping("/accounts/{id}/unblock")
    public String unblockAccount(@PathVariable Long id, RedirectAttributes ra) {
        accountService.unblockAccount(id);
        ra.addFlashAttribute("success", "Рахунок розблоковано");
        return "redirect:/admin/accounts";
    }

    @GetMapping("/transactions")
    public String transactions(Model model) {
        model.addAttribute("transactions", transactionService.findAll());
        return "admin/transactions";
    }
}
