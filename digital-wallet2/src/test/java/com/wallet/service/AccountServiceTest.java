package com.wallet.service;

import com.wallet.dto.AccountCreateDto;
import com.wallet.dto.DepositWithdrawDto;
import com.wallet.exception.AccountBlockedException;
import com.wallet.exception.InsufficientFundsException;
import com.wallet.model.Account;
import com.wallet.model.User;
import com.wallet.model.enums.AccountStatus;
import com.wallet.model.enums.AccountType;
import com.wallet.model.enums.Category;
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
@DisplayName("AccountService Tests")
class AccountServiceTest {

    @Mock AccountRepository accountRepository;
    @Mock TransactionRepository transactionRepository;
    @InjectMocks AccountService accountService;

    private Account makeAccount(Long id, BigDecimal balance, AccountStatus status) {
        Account a = new Account();
        a.setId(id);
        a.setBalance(balance);
        a.setCurrency("UAH");
        a.setStatus(status);
        a.setAccountNumber("UA" + id);
        return a;
    }

    private DepositWithdrawDto dto(double amount) {
        DepositWithdrawDto d = new DepositWithdrawDto();
        d.setAmount(BigDecimal.valueOf(amount));
        d.setCategory(Category.OTHER);
        return d;
    }

    @Test
    @DisplayName("Депозит збільшує баланс рахунку")
    void deposit_increasesBalance() {
        Account acc = makeAccount(1L, new BigDecimal("1000.00"), AccountStatus.ACTIVE);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(acc));
        when(accountRepository.save(any())).thenReturn(acc);
        when(transactionRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        accountService.deposit(1L, dto(500.00));
        assertThat(acc.getBalance()).isEqualByComparingTo("1500.00");
    }

    @Test
    @DisplayName("Зняття зменшує баланс рахунку")
    void withdraw_decreasesBalance() {
        Account acc = makeAccount(1L, new BigDecimal("2000.00"), AccountStatus.ACTIVE);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(acc));
        when(accountRepository.save(any())).thenReturn(acc);
        when(transactionRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        accountService.withdraw(1L, dto(800.00));
        assertThat(acc.getBalance()).isEqualByComparingTo("1200.00");
    }

    @Test
    @DisplayName("Зняття більше балансу кидає InsufficientFundsException")
    void withdraw_insufficientFunds_throws() {
        Account acc = makeAccount(1L, new BigDecimal("100.00"), AccountStatus.ACTIVE);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(acc));
        assertThatThrownBy(() -> accountService.withdraw(1L, dto(500.00)))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    @DisplayName("Депозит на заблокований рахунок кидає AccountBlockedException")
    void deposit_blockedAccount_throws() {
        Account acc = makeAccount(2L, BigDecimal.ZERO, AccountStatus.BLOCKED);
        when(accountRepository.findById(2L)).thenReturn(Optional.of(acc));
        assertThatThrownBy(() -> accountService.deposit(2L, dto(100.00)))
                .isInstanceOf(AccountBlockedException.class);
    }

    @Test
    @DisplayName("Блокування рахунку змінює статус на BLOCKED")
    void blockAccount_setsBlocked() {
        Account acc = makeAccount(1L, BigDecimal.ZERO, AccountStatus.ACTIVE);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(acc));
        when(accountRepository.save(any())).thenReturn(acc);
        accountService.blockAccount(1L);
        assertThat(acc.getStatus()).isEqualTo(AccountStatus.BLOCKED);
    }

    @Test
    @DisplayName("Створення рахунку зберігає коректні дані")
    void createAccount_savesCorrectData() {
        User user = new User();
        user.setId(1L);
        user.setEmail("u@test.com");
        AccountCreateDto dto = new AccountCreateDto();
        dto.setType(AccountType.SAVINGS);
        dto.setCurrency("USD");
        when(accountRepository.save(any())).thenAnswer(i -> {
            Account a = i.getArgument(0);
            a.setId(10L);
            return a;
        });
        Account result = accountService.createAccount(user, dto);
        assertThat(result.getType()).isEqualTo(AccountType.SAVINGS);
        assertThat(result.getCurrency()).isEqualTo("USD");
        assertThat(result.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
