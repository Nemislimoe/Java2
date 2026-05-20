package com.wallet.controller;

import com.wallet.model.Account;
import com.wallet.model.User;
import com.wallet.service.AccountService;
import com.wallet.service.TransactionService;
import com.wallet.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class DashboardController {
    private final UserService userService;
    private final AccountService accountService;
    private final TransactionService transactionService;

    public DashboardController(UserService userService, AccountService accountService, TransactionService transactionService) {
        this.userService = userService;
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails ud, Model model) {
        User user = userService.findByEmail(ud.getUsername());
        List<Account> accounts = accountService.findByUser(user);
        BigDecimal totalBalance = accounts.stream().filter(Account::isActive)
                .map(Account::getBalance).reduce(BigDecimal.ZERO, BigDecimal::add);
        long totalTx = accounts.stream()
                .mapToLong(a -> transactionService.findByAccount(a).size()).sum();
        model.addAttribute("user", user);
        model.addAttribute("accounts", accounts);
        model.addAttribute("totalBalance", totalBalance);
        model.addAttribute("totalTx", totalTx);
        return "dashboard";
    }

    @GetMapping("/")
    public String root() { return "redirect:/dashboard"; }
}
