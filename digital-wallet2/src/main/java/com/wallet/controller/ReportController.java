package com.wallet.controller;

import com.wallet.model.Account;
import com.wallet.model.User;
import com.wallet.service.AccountService;
import com.wallet.service.ReportService;
import com.wallet.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/reports")
public class ReportController {
    private static final Logger log = LoggerFactory.getLogger(ReportController.class);

    private final ReportService reportService;
    private final AccountService accountService;
    private final UserService userService;

    public ReportController(ReportService rs, AccountService as, UserService us) {
        this.reportService = rs; this.accountService = as; this.userService = us;
    }

    @GetMapping
    public String reportsPage(@AuthenticationPrincipal UserDetails ud, Model model) {
        User user = userService.findByEmail(ud.getUsername());
        List<Account> accounts = accountService.findByUser(user);
        model.addAttribute("accounts", accounts);
        model.addAttribute("user", user);
        model.addAttribute("currentYear", LocalDate.now().getYear());
        model.addAttribute("currentMonth", LocalDate.now().getMonthValue());
        return "reports";
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<FileSystemResource> accountReport(@PathVariable Long accountId,
                                                             @AuthenticationPrincipal UserDetails ud) {
        User user = userService.findByEmail(ud.getUsername());
        Account account = accountService.findById(accountId);
        if (!account.getUser().getId().equals(user.getId()) && !user.isAdmin())
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        try {
            return buildFileResponse(reportService.generateAccountReport(account));
        } catch (Exception e) {
            log.error("Report error", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/user")
    public ResponseEntity<FileSystemResource> userReport(@AuthenticationPrincipal UserDetails ud) {
        User user = userService.findByEmail(ud.getUsername());
        try {
            return buildFileResponse(reportService.generateUserReport(user));
        } catch (Exception e) {
            log.error("Report error", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/monthly")
    public ResponseEntity<FileSystemResource> monthlyReport(
            @RequestParam(defaultValue = "0") int year,
            @RequestParam(defaultValue = "0") int month) {
        if (year == 0) year = LocalDate.now().getYear();
        if (month == 0) month = LocalDate.now().getMonthValue();
        try {
            return buildFileResponse(reportService.generateMonthlyReport(year, month));
        } catch (Exception e) {
            log.error("Report error", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/history/{accountId}")
    public ResponseEntity<FileSystemResource> historyReport(@PathVariable Long accountId,
                                                             @AuthenticationPrincipal UserDetails ud) {
        User user = userService.findByEmail(ud.getUsername());
        Account account = accountService.findById(accountId);
        if (!account.getUser().getId().equals(user.getId()) && !user.isAdmin())
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        try {
            return buildFileResponse(reportService.generateTransactionHistory(account));
        } catch (Exception e) {
            log.error("Report error", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    private ResponseEntity<FileSystemResource> buildFileResponse(String path) {
        File file = new File(path);
        String contentType = path.endsWith(".csv") ? "text/csv;charset=UTF-8" : "text/plain;charset=UTF-8";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(new FileSystemResource(file));
    }
}
