package com.wallet.controller;

import com.wallet.model.Account;
import com.wallet.model.Transaction;
import com.wallet.model.User;
import com.wallet.model.enums.Category;
import com.wallet.service.AccountService;
import com.wallet.service.TransactionService;
import com.wallet.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/analytics")
public class AnalyticsController {
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final UserService userService;

    public AnalyticsController(AccountService as, TransactionService ts, UserService us) {
        this.accountService = as; this.transactionService = ts; this.userService = us;
    }

    @GetMapping
    public String analytics(@AuthenticationPrincipal UserDetails ud,
                            @RequestParam(required = false) Long accountId,
                            @RequestParam(required = false, defaultValue = "30") int days,
                            Model model) {
        User user = userService.findByEmail(ud.getUsername());
        List<Account> accounts = accountService.findByUser(user);
        Account selected = (accountId != null) ? accountService.findById(accountId)
                : (accounts.isEmpty() ? null : accounts.get(0));

        if (selected != null) {
            LocalDateTime from = LocalDateTime.now().minusDays(days);
            LocalDateTime to = LocalDateTime.now();
            BigDecimal totalExpenses = transactionService.sumOutgoingByPeriod(selected, from, to);
            Map<Category, BigDecimal> byCategory = transactionService.expensesByCategory(selected);
            Transaction largest = transactionService.largestTransaction(selected);
            BigDecimal average = transactionService.averageTransaction(selected);
            List<Transaction> top5 = transactionService.top5Expenses(selected);

            model.addAttribute("selectedAccount", selected);
            model.addAttribute("totalExpenses", totalExpenses);
            model.addAttribute("byCategory", byCategory);
            model.addAttribute("largest", largest);
            model.addAttribute("average", average);
            model.addAttribute("top5", top5);
            model.addAttribute("days", days);
        }
        model.addAttribute("accounts", accounts);
        return "analytics";
    }
}
