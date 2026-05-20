package com.wallet.service;

import com.wallet.dto.AccountCreateDto;
import com.wallet.dto.DepositWithdrawDto;
import com.wallet.exception.AccountBlockedException;
import com.wallet.exception.InsufficientFundsException;
import com.wallet.exception.ResourceNotFoundException;
import com.wallet.model.Account;
import com.wallet.model.Transaction;
import com.wallet.model.User;
import com.wallet.model.enums.AccountStatus;
import com.wallet.model.enums.TransactionStatus;
import com.wallet.model.enums.TransactionType;
import com.wallet.repository.AccountRepository;
import com.wallet.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

@Service
@Transactional
public class AccountService {
    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public Account createAccount(User user, AccountCreateDto dto) {
        Account account = new Account();
        account.setUser(user);
        account.setType(dto.getType());
        account.setCurrency(dto.getCurrency());
        account.setStatus(AccountStatus.ACTIVE);
        account.setAccountNumber(generateAccountNumber());
        Account saved = accountRepository.save(account);
        log.info("Account created: {} for user {}", saved.getAccountNumber(), user.getEmail());
        return saved;
    }

    @Transactional(readOnly = true)
    public Account findById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Рахунок не знайдено: " + id));
    }

    @Transactional(readOnly = true)
    public List<Account> findByUser(User user) { return accountRepository.findByUser(user); }

    @Transactional(readOnly = true)
    public List<Account> findAll() { return accountRepository.findAll(); }

    public void deposit(Long accountId, DepositWithdrawDto dto) {
        Account account = findById(accountId);
        validateActive(account);
        account.credit(dto.getAmount());
        accountRepository.save(account);

        Transaction tx = new Transaction();
        tx.setToAccount(account);
        tx.setAmount(dto.getAmount());
        tx.setCurrency(account.getCurrency());
        tx.setType(TransactionType.DEPOSIT);
        tx.setStatus(TransactionStatus.COMPLETED);
        tx.setDescription(dto.getDescription() != null ? dto.getDescription() : "Поповнення рахунку");
        tx.setCategory(dto.getCategory());
        transactionRepository.save(tx);
        log.info("Deposit {} to account {}", dto.getAmount(), account.getAccountNumber());
    }

    public void withdraw(Long accountId, DepositWithdrawDto dto) {
        Account account = findById(accountId);
        validateActive(account);
        if (!account.hasSufficientFunds(dto.getAmount()))
            throw new InsufficientFundsException("Недостатньо коштів на рахунку " + account.getAccountNumber());
        account.debit(dto.getAmount());
        accountRepository.save(account);

        Transaction tx = new Transaction();
        tx.setFromAccount(account);
        tx.setAmount(dto.getAmount());
        tx.setCurrency(account.getCurrency());
        tx.setType(TransactionType.WITHDRAWAL);
        tx.setStatus(TransactionStatus.COMPLETED);
        tx.setDescription(dto.getDescription() != null ? dto.getDescription() : "Зняття коштів");
        tx.setCategory(dto.getCategory());
        transactionRepository.save(tx);
        log.info("Withdrawal {} from account {}", dto.getAmount(), account.getAccountNumber());
    }

    public void blockAccount(Long accountId) {
        Account account = findById(accountId);
        account.setStatus(AccountStatus.BLOCKED);
        accountRepository.save(account);
    }

    public void unblockAccount(Long accountId) {
        Account account = findById(accountId);
        account.setStatus(AccountStatus.ACTIVE);
        accountRepository.save(account);
    }

    public void applyDailyInterest() {
        List<Account> accounts = accountRepository.findAllActiveSavingsAccounts();
        BigDecimal dailyRate = new BigDecimal("0.03").divide(new BigDecimal("365"), 10, RoundingMode.HALF_UP);
        for (Account account : accounts) {
            if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal interest = account.getBalance().multiply(dailyRate).setScale(2, RoundingMode.HALF_UP);
                account.credit(interest);
                accountRepository.save(account);
                Transaction tx = new Transaction();
                tx.setToAccount(account);
                tx.setAmount(interest);
                tx.setCurrency(account.getCurrency());
                tx.setType(TransactionType.DEPOSIT);
                tx.setStatus(TransactionStatus.COMPLETED);
                tx.setDescription("Щоденне нарахування відсотків (3% річних)");
                transactionRepository.save(tx);
            }
        }
        log.info("Daily interest applied to {} savings accounts", accounts.size());
    }

    public void applyMonthlyFee() {
        List<Account> accounts = accountRepository.findAllActiveAccounts();
        BigDecimal fee = new BigDecimal("50.00");
        for (Account account : accounts) {
            if (account.getBalance().compareTo(fee) >= 0) {
                account.debit(fee);
                accountRepository.save(account);
                Transaction tx = new Transaction();
                tx.setFromAccount(account);
                tx.setAmount(fee);
                tx.setCurrency(account.getCurrency());
                tx.setType(TransactionType.FEE);
                tx.setStatus(TransactionStatus.COMPLETED);
                tx.setDescription("Щомісячна комісія за обслуговування рахунку");
                transactionRepository.save(tx);
            }
        }
        log.info("Monthly fee applied to {} accounts", accounts.size());
    }

    private void validateActive(Account account) {
        if (!account.isActive())
            throw new AccountBlockedException("Рахунок " + account.getAccountNumber() + " заблоковано або закрито");
    }

    private String generateAccountNumber() {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        return "UA" + ts + String.format("%06d", new Random().nextInt(1_000_000));
    }

    @Transactional(readOnly = true)
    public long countAll() { return accountRepository.count(); }
}
