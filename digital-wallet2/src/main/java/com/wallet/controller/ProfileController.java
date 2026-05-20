package com.wallet.controller;

import com.wallet.dto.ChangePasswordDto;
import com.wallet.model.User;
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
@RequestMapping("/profile")
public class ProfileController {
    private final UserService userService;

    public ProfileController(UserService userService) { this.userService = userService; }

    @GetMapping
    public String profile(@AuthenticationPrincipal UserDetails ud, Model model) {
        User user = userService.findByEmail(ud.getUsername());
        model.addAttribute("user", user);
        model.addAttribute("changePasswordDto", new ChangePasswordDto());
        return "profile";
    }

    @PostMapping("/change-password")
    public String changePassword(@AuthenticationPrincipal UserDetails ud,
                                 @Valid @ModelAttribute("changePasswordDto") ChangePasswordDto dto,
                                 BindingResult result, Model model, RedirectAttributes ra) {
        User user = userService.findByEmail(ud.getUsername());
        if (result.hasErrors()) {
            model.addAttribute("user", user);
            return "profile";
        }
        try {
            userService.changePassword(user, dto);
            ra.addFlashAttribute("success", "Пароль успішно змінено!");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }
}
