package com.wallet.service;

import com.wallet.dto.TransferDto;
import com.wallet.exception.AccountBlockedException;
import com.wallet.exception.InsufficientFundsException;
import com.wallet.model.Account;
import com.wallet.model.Transaction;
import com.wallet.model.enums.AccountStatus;
import com.wallet.model.enums.Category;
import com.wallet.model.enums.TransactionType;
import com.wallet.repository.AccountRepository;
import com.wallet.repository.TransactionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TransactionService Tests")
class TransactionServiceTest {

    @Mock TransactionRepository transactionRepository;
    @Mock AccountRepository accountRepository;
    @InjectMocks TransactionService transactionService;

    private Account makeAccount(Long id, BigDecimal balance, AccountStatus status) {
        Account a = new Account();
        a.setId(id); a.setBalance(balance);
        a.setCurrency("UAH"); a.setStatus(status);
        a.setAccountNumber("UA" + id);
        return a;
    }

    private TransferDto transferDto(Long from, Long to, double amount) {
        TransferDto dto = new TransferDto();
        dto.setFromAccountId(from); dto.setToAccountId(to);
        dto.setAmount(BigDecimal.valueOf(amount));
        dto.setCategory(Category.OTHER);
        return dto;
    }

    @Test
    @DisplayName("Переказ списує кошти + 2% комісії")
    void transfer_correctAmountWithFee() {
        Account from = makeAccount(1L, new BigDecimal("1000.00"), AccountStatus.ACTIVE);
        Account to   = makeAccount(2L, new BigDecimal("500.00"),  AccountStatus.ACTIVE);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(from));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(to));
        when(accountRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(transactionRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        transactionService.transfer(transferDto(1L, 2L, 100.00));

        assertThat(from.getBalance()).isEqualByComparingTo("898.00"); // 1000 - 100 - 2
        assertThat(to.getBalance()).isEqualByComparingTo("600.00");   // 500 + 100
    }

    @Test
    @DisplayName("Переказ без коштів кидає InsufficientFundsException")
    void transfer_insufficientFunds_throws() {
        Account from = makeAccount(1L, new BigDecimal("50.00"), AccountStatus.ACTIVE);
        Account to   = makeAccount(2L, BigDecimal.ZERO, AccountStatus.ACTIVE);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(from));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(to));
        assertThatThrownBy(() -> transactionService.transfer(transferDto(1L, 2L, 100.00)))
                .isInstanceOf(InsufficientFundsException.class);
        verify(accountRepository, never()).save(any());
    }

    @Test
    @DisplayName("Переказ із заблокованого рахунку кидає AccountBlockedException")
    void transfer_fromBlocked_throws() {
        Account from = makeAccount(1L, new BigDecimal("1000.00"), AccountStatus.BLOCKED);
        Account to   = makeAccount(2L, BigDecimal.ZERO, AccountStatus.ACTIVE);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(from));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(to));
        assertThatThrownBy(() -> transactionService.transfer(transferDto(1L, 2L, 100.00)))
                .isInstanceOf(AccountBlockedException.class)
                .hasMessageContaining("відправника");
    }

    @Test
    @DisplayName("Переказ на заблокований рахунок кидає AccountBlockedException")
    void transfer_toBlocked_throws() {
        Account from = makeAccount(1L, new BigDecimal("1000.00"), AccountStatus.ACTIVE);
        Account to   = makeAccount(2L, BigDecimal.ZERO, AccountStatus.BLOCKED);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(from));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(to));
        assertThatThrownBy(() -> transactionService.transfer(transferDto(1L, 2L, 100.00)))
                .isInstanceOf(AccountBlockedException.class)
                .hasMessageContaining("отримувача");
    }

    @Test
    @DisplayName("Переказ створює 2 транзакції: TRANSFER та FEE")
    void transfer_createsTwoTransactions() {
        Account from = makeAccount(1L, new BigDecimal("1000.00"), AccountStatus.ACTIVE);
        Account to   = makeAccount(2L, BigDecimal.ZERO, AccountStatus.ACTIVE);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(from));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(to));
        when(accountRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        when(transactionRepository.save(captor.capture())).thenAnswer(i -> i.getArgument(0));

        transactionService.transfer(transferDto(1L, 2L, 200.00));

        assertThat(captor.getAllValues()).hasSize(2);
        assertThat(captor.getAllValues().get(0).getType()).isEqualTo(TransactionType.TRANSFER);
        assertThat(captor.getAllValues().get(1).getType()).isEqualTo(TransactionType.FEE);
        assertThat(captor.getAllValues().get(1).getAmount()).isEqualByComparingTo("4.00");
    }
}
