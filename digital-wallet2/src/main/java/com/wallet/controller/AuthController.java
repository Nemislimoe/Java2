package com.wallet.controller;

import com.wallet.dto.UserRegistrationDto;
import com.wallet.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {
    private final UserService userService;
    public AuthController(UserService userService) { this.userService = userService; }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout, Model model) {
        if (error != null) model.addAttribute("error", "Невірний email або пароль. Або акаунт заблоковано.");
        if (logout != null) model.addAttribute("message", "Ви успішно вийшли з системи.");
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") UserRegistrationDto dto,
                           BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) return "auth/register";
        if (!dto.isPasswordMatch()) {
            result.rejectValue("confirmPassword", "error.user", "Паролі не співпадають");
            return "auth/register";
        }
        try {
            userService.register(dto);
            ra.addFlashAttribute("success", "Реєстрація успішна! Увійдіть у систему.");
            return "redirect:/auth/login";
        } catch (IllegalArgumentException e) {
            result.rejectValue("email", "error.user", e.getMessage());
            return "auth/register";
        }
    }
}
