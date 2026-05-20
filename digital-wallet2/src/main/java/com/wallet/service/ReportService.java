package com.wallet.service;

import com.wallet.model.Account;
import com.wallet.model.Transaction;
import com.wallet.model.User;
import com.wallet.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService {
    private static final Logger log = LoggerFactory.getLogger(ReportService.class);
    private static final String DIR = "./reports/";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private final TransactionRepository transactionRepository;

    public ReportService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public String generateAccountReport(Account account) throws IOException {
        ensureDir();
        String filename = DIR + "account_" + account.getAccountNumber() + "_"
                + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".csv";
        List<Transaction> txs = transactionRepository.findByAccount(account);
        try (PrintWriter w = new PrintWriter(new FileWriter(filename))) {
            w.println("=== Звіт по рахунку ===");
            w.println("Рахунок," + account.getAccountNumber());
            w.println("Тип," + account.getType());
            w.println("Валюта," + account.getCurrency());
            w.println("Баланс," + account.getBalance());
            w.println("Статус," + account.getStatus());
            w.println("Відкрито," + account.getCreatedAt().format(FMT));
            w.println();
            w.println("ID,Тип,Сума,Валюта,Опис,Категорія,Дата,Статус");
            for (Transaction t : txs)
                w.printf("%d,%s,%.2f,%s,%s,%s,%s,%s%n",
                        t.getId(), t.getType(), t.getAmount(), t.getCurrency(),
                        safe(t.getDescription()), t.getCategory(), t.getTimestamp().format(FMT), t.getStatus());
        }
        log.info("Account report generated: {}", filename);
        return filename;
    }

    public String generateUserReport(User user) throws IOException {
        ensureDir();
        String filename = DIR + "user_" + user.getId() + "_"
                + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".csv";
        try (PrintWriter w = new PrintWriter(new FileWriter(filename))) {
            w.println("=== Звіт по користувачу ===");
            w.println("ID," + user.getId());
            w.println("Ім'я," + user.getName());
            w.println("Email," + user.getEmail());
            w.println("Роль," + user.getRole());
            w.println("Статус," + user.getStatus());
            w.println("Зареєстрований," + user.getCreatedAt().format(FMT));
            w.println();
            w.println("Номер,Тип,Баланс,Валюта,Статус,Відкрито");
            for (Account acc : user.getAccounts())
                w.printf("%s,%s,%.2f,%s,%s,%s%n",
                        acc.getAccountNumber(), acc.getType(), acc.getBalance(),
                        acc.getCurrency(), acc.getStatus(), acc.getCreatedAt().format(FMT));
        }
        return filename;
    }

    public String generateMonthlyReport(int year, int month) throws IOException {
        ensureDir();
        String filename = DIR + "monthly_" + year + "_" + String.format("%02d", month) + ".csv";
        LocalDateTime from = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime to = from.plusMonths(1).minusSeconds(1);
        List<Transaction> txs = transactionRepository.findByTimestampBetweenOrderByTimestampDesc(from, to);
        BigDecimal deposits = txs.stream().filter(t -> t.getType().name().equals("DEPOSIT"))
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal withdrawals = txs.stream().filter(t -> t.getType().name().equals("WITHDRAWAL") || t.getType().name().equals("TRANSFER"))
                .map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        try (PrintWriter w = new PrintWriter(new FileWriter(filename))) {
            w.printf("=== Місячний фінансовий звіт %02d/%d ===%n", month, year);
            w.println("Дата генерації," + LocalDateTime.now().format(FMT));
            w.println("Всього транзакцій," + txs.size());
            w.printf("Загальні надходження,%.2f%n", deposits);
            w.printf("Загальні витрати,%.2f%n", withdrawals);
            w.println();
            w.println("ID,Тип,Сума,Валюта,Опис,Дата,Статус");
            for (Transaction t : txs)
                w.printf("%d,%s,%.2f,%s,%s,%s,%s%n",
                        t.getId(), t.getType(), t.getAmount(), t.getCurrency(),
                        safe(t.getDescription()), t.getTimestamp().format(FMT), t.getStatus());
        }
        return filename;
    }

    public String generateTransactionHistory(Account account) throws IOException {
        ensureDir();
        String filename = DIR + "history_" + account.getAccountNumber() + ".txt";
        List<Transaction> txs = transactionRepository.findByAccount(account);
        try (PrintWriter w = new PrintWriter(new FileWriter(filename))) {
            w.println("=== Історія транзакцій ===");
            w.println("Рахунок: " + account.getAccountNumber());
            w.println("Згенеровано: " + LocalDateTime.now().format(FMT));
            w.println("=".repeat(60));
            for (Transaction t : txs)
                w.printf("[%s] %s | %.2f %s | %s | %s%n",
                        t.getTimestamp().format(FMT), t.getType(),
                        t.getAmount(), t.getCurrency(), safe(t.getDescription()), t.getStatus());
        }
        return filename;
    }

    private void ensureDir() throws IOException {
        Path dir = Paths.get(DIR);
        if (!Files.exists(dir)) Files.createDirectories(dir);
    }

    private String safe(String s) { return s == null ? "" : s.replace(",", ";"); }
}
