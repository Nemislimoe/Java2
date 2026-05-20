package com.wallet.service;

import com.wallet.dto.TransferDto;
import com.wallet.exception.AccountBlockedException;
import com.wallet.exception.InsufficientFundsException;
import com.wallet.exception.ResourceNotFoundException;
import com.wallet.model.Account;
import com.wallet.model.Transaction;
import com.wallet.model.enums.Category;
import com.wallet.model.enums.TransactionStatus;
import com.wallet.model.enums.TransactionType;
import com.wallet.repository.AccountRepository;
import com.wallet.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class TransactionService {
    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionService(TransactionRepository transactionRepository, AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    public void transfer(TransferDto dto) {
        Account from = accountRepository.findById(dto.getFromAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Рахунок не знайдено: " + dto.getFromAccountId()));
        Account to = accountRepository.findById(dto.getToAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Рахунок не знайдено: " + dto.getToAccountId()));

        if (!from.isActive()) throw new AccountBlockedException("Рахунок відправника заблоковано");
        if (!to.isActive()) throw new AccountBlockedException("Рахунок отримувача заблоковано");

        BigDecimal fee = dto.getAmount().multiply(new BigDecimal("0.02")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalDebit = dto.getAmount().add(fee);

        if (!from.hasSufficientFunds(totalDebit))
            throw new InsufficientFundsException(
                    String.format("Недостатньо коштів. Потрібно: %.2f (+ %.2f комісія)", dto.getAmount(), fee));

        from.debit(totalDebit);
        to.credit(dto.getAmount());
        accountRepository.save(from);
        accountRepository.save(to);

        Transaction transfer = new Transaction();
        transfer.setFromAccount(from);
        transfer.setToAccount(to);
        transfer.setAmount(dto.getAmount());
        transfer.setCurrency(from.getCurrency());
        transfer.setType(TransactionType.TRANSFER);
        transfer.setStatus(TransactionStatus.COMPLETED);
        transfer.setDescription(dto.getDescription() != null ? dto.getDescription() : "Переказ коштів");
        transfer.setCategory(dto.getCategory());
        transactionRepository.save(transfer);

        Transaction feeTx = new Transaction();
        feeTx.setFromAccount(from);
        feeTx.setAmount(fee);
        feeTx.setCurrency(from.getCurrency());
        feeTx.setType(TransactionType.FEE);
        feeTx.setStatus(TransactionStatus.COMPLETED);
        feeTx.setDescription("Комісія за переказ (2%)");
        transactionRepository.save(feeTx);

        log.info("Transfer {} from {} to {}, fee={}", dto.getAmount(),
                from.getAccountNumber(), to.getAccountNumber(), fee);
    }

    @Transactional(readOnly = true)
    public List<Transaction> findByAccount(Account account) {
        return transactionRepository.findByAccount(account);
    }

    @Transactional(readOnly = true)
    public List<Transaction> findAll() {
        return transactionRepository.findAllByOrderByTimestampDesc(PageRequest.of(0, 500)).getContent();
    }

    @Transactional(readOnly = true)
    public long countAll() { return transactionRepository.count(); }

    @Transactional(readOnly = true)
    public BigDecimal sumOutgoingByPeriod(Account account, LocalDateTime from, LocalDateTime to) {
        return transactionRepository.sumOutgoingByAccountAndPeriod(account, from, to);
    }

    @Transactional(readOnly = true)
    public Map<Category, BigDecimal> expensesByCategory(Account account) {
        List<Object[]> rows = transactionRepository.sumByCategory(account);
        Map<Category, BigDecimal> result = new LinkedHashMap<>();
        for (Object[] row : rows) result.put((Category) row[0], (BigDecimal) row[1]);
        return result;
    }

    @Transactional(readOnly = true)
    public Transaction largestTransaction(Account account) {
        List<Transaction> list = transactionRepository.findLargestByAccount(account, PageRequest.of(0, 1));
        return list.isEmpty() ? null : list.get(0);
    }

    @Transactional(readOnly = true)
    public BigDecimal averageTransaction(Account account) {
        BigDecimal avg = transactionRepository.avgByAccount(account);
        return avg != null ? avg.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<Transaction> top5Expenses(Account account) {
        return transactionRepository.findTop5ByAccount(account, PageRequest.of(0, 5));
    }
}
