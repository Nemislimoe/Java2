package com.wallet.controller;

import com.wallet.dto.AccountCreateDto;
import com.wallet.dto.DepositWithdrawDto;
import com.wallet.model.Account;
import com.wallet.model.User;
import com.wallet.service.AccountService;
import com.wallet.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/accounts")
public class AccountController {
    private final AccountService accountService;
    private final UserService userService;

    public AccountController(AccountService accountService, UserService userService) {
        this.accountService = accountService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails ud, Model model) {
        User user = userService.findByEmail(ud.getUsername());
        model.addAttribute("accounts", accountService.findByUser(user));
        model.addAttribute("user", user);
        return "accounts/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("account", new AccountCreateDto());
        return "accounts/create";
    }

    @PostMapping("/create")
    public String create(@AuthenticationPrincipal UserDetails ud,
                         @Valid @ModelAttribute("account") AccountCreateDto dto,
                         BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) return "accounts/create";
        User user = userService.findByEmail(ud.getUsername());
        Account acc = accountService.createAccount(user, dto);
        ra.addFlashAttribute("success", "Рахунок " + acc.getAccountNumber() + " успішно створено!");
        return "redirect:/accounts";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, @AuthenticationPrincipal UserDetails ud, Model model) {
        Account account = accountService.findById(id);
        User user = userService.findByEmail(ud.getUsername());
        if (!account.getUser().getId().equals(user.getId()) && !user.isAdmin())
            return "redirect:/accounts";
        model.addAttribute("account", account);
        model.addAttribute("depositDto", new DepositWithdrawDto());
        model.addAttribute("withdrawDto", new DepositWithdrawDto());
        return "accounts/detail";
    }

    @PostMapping("/{id}/deposit")
    public String deposit(@PathVariable Long id,
                          @Valid @ModelAttribute("depositDto") DepositWithdrawDto dto,
                          BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) { ra.addFlashAttribute("error", "Невірна сума"); return "redirect:/accounts/" + id; }
        accountService.deposit(id, dto);
        ra.addFlashAttribute("success", "Рахунок поповнено на " + dto.getAmount());
        return "redirect:/accounts/" + id;
    }

    @PostMapping("/{id}/withdraw")
    public String withdraw(@PathVariable Long id,
                           @Valid @ModelAttribute("withdrawDto") DepositWithdrawDto dto,
                           BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) { ra.addFlashAttribute("error", "Невірна сума"); return "redirect:/accounts/" + id; }
        accountService.withdraw(id, dto);
        ra.addFlashAttribute("success", "Знято " + dto.getAmount() + " з рахунку");
        return "redirect:/accounts/" + id;
    }

    @PostMapping("/{id}/block")
    public String block(@PathVariable Long id, RedirectAttributes ra) {
        accountService.blockAccount(id);
        ra.addFlashAttribute("success", "Рахунок заблоковано");
        return "redirect:/accounts/" + id;
    }

    @PostMapping("/{id}/unblock")
    public String unblock(@PathVariable Long id, RedirectAttributes ra) {
        accountService.unblockAccount(id);
        ra.addFlashAttribute("success", "Рахунок розблоковано");
        return "redirect:/accounts/" + id;
    }
}
