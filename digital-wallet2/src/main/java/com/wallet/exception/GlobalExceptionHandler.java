package com.wallet.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(InsufficientFundsException.class)
    public String handleInsufficientFunds(InsufficientFundsException ex, Model model) {
        log.warn("Insufficient funds: {}", ex.getMessage());
        model.addAttribute("error", ex.getMessage());
        return "error/wallet-error";
    }

    @ExceptionHandler(AccountBlockedException.class)
    public String handleAccountBlocked(AccountBlockedException ex, Model model) {
        log.warn("Account blocked: {}", ex.getMessage());
        model.addAttribute("error", ex.getMessage());
        return "error/wallet-error";
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException ex, Model model) {
        log.warn("Not found: {}", ex.getMessage());
        model.addAttribute("error", ex.getMessage());
        return "error/wallet-error";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException ex, Model model) {
        log.warn("Illegal argument: {}", ex.getMessage());
        model.addAttribute("error", ex.getMessage());
        return "error/wallet-error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneral(Exception ex, Model model) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        model.addAttribute("error", "Сталася внутрішня помилка. Спробуйте пізніше.");
        return "error/wallet-error";
    }
}
