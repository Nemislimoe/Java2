package com.wallet.controller;

import com.wallet.dto.TransferDto;
import com.wallet.model.Account;
import com.wallet.model.Transaction;
import com.wallet.model.User;
import com.wallet.service.AccountService;
import com.wallet.service.TransactionService;
import com.wallet.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/transactions")
public class TransactionController {
    private final TransactionService transactionService;
    private final AccountService accountService;
    private final UserService userService;

    public TransactionController(TransactionService ts, AccountService as, UserService us) {
        this.transactionService = ts; this.accountService = as; this.userService = us;
    }

    @GetMapping
    public String history(@AuthenticationPrincipal UserDetails ud, Model model) {
        User user = userService.findByEmail(ud.getUsername());
        List<Account> accounts = accountService.findByUser(user);
        List<Transaction> allTx = accounts.stream()
                .flatMap(a -> transactionService.findByAccount(a).stream())
                .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                .toList();
        model.addAttribute("transactions", allTx);
        model.addAttribute("accounts", accounts);
        return "transactions/history";
    }

    @GetMapping("/account/{accountId}")
    public String accountHistory(@PathVariable Long accountId, @AuthenticationPrincipal UserDetails ud, Model model) {
        Account account = accountService.findById(accountId);
        User user = userService.findByEmail(ud.getUsername());
        if (!account.getUser().getId().equals(user.getId()) && !user.isAdmin())
            return "redirect:/transactions";
        model.addAttribute("transactions", transactionService.findByAccount(account));
        model.addAttribute("account", account);
        return "transactions/history";
    }

    @GetMapping("/transfer")
    public String transferForm(@AuthenticationPrincipal UserDetails ud, Model model) {
        User user = userService.findByEmail(ud.getUsername());
        model.addAttribute("transfer", new TransferDto());
        model.addAttribute("myAccounts", accountService.findByUser(user));
        model.addAttribute("allAccounts", accountService.findAll());
        return "transactions/transfer";
    }

    @PostMapping("/transfer")
    public String transfer(@Valid @ModelAttribute("transfer") TransferDto dto,
                           BindingResult result, @AuthenticationPrincipal UserDetails ud,
                           Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            User user = userService.findByEmail(ud.getUsername());
            model.addAttribute("myAccounts", accountService.findByUser(user));
            model.addAttribute("allAccounts", accountService.findAll());
            return "transactions/transfer";
        }
        if (dto.getFromAccountId().equals(dto.getToAccountId())) {
            ra.addFlashAttribute("error", "Не можна переказати кошти на той самий рахунок");
            return "redirect:/transactions/transfer";
        }
        transactionService.transfer(dto);
        ra.addFlashAttribute("success", "Переказ успішно виконано!");
        return "redirect:/transactions";
    }
}
