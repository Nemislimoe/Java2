package com.wallet.config;

import com.wallet.model.Account;
import com.wallet.model.User;
import com.wallet.model.enums.*;
import com.wallet.repository.AccountRepository;
import com.wallet.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        User admin = new User();
        admin.setName("Адміністратор");
        admin.setEmail("admin@wallet.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(Role.ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
        userRepository.save(admin);

        User user = new User();
        user.setName("Іван Петренко");
        user.setEmail("user@wallet.com");
        user.setPassword(passwordEncoder.encode("user123"));
        user.setRole(Role.USER);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);

        Account debit = new Account();
        debit.setUser(user);
        debit.setType(AccountType.DEBIT);
        debit.setCurrency("UAH");
        debit.setBalance(new BigDecimal("15000.00"));
        debit.setStatus(AccountStatus.ACTIVE);
        debit.setAccountNumber(genNumber());
        accountRepository.save(debit);

        Account savings = new Account();
        savings.setUser(user);
        savings.setType(AccountType.SAVINGS);
        savings.setCurrency("UAH");
        savings.setBalance(new BigDecimal("50000.00"));
        savings.setStatus(AccountStatus.ACTIVE);
        savings.setAccountNumber(genNumber());
        accountRepository.save(savings);

        log.info("=== Demo data initialized ===");
        log.info("Admin: admin@wallet.com / admin123");
        log.info("User:  user@wallet.com  / user123");
    }

    private String genNumber() {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        return "UA" + ts + String.format("%06d", new Random().nextInt(1_000_000));
    }
}
