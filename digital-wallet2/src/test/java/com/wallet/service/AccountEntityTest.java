package com.wallet.service;

import com.wallet.model.Account;
import com.wallet.model.enums.AccountStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Account Entity Tests")
class AccountEntityTest {

    private Account makeAccount(BigDecimal balance, AccountStatus status) {
        Account a = new Account();
        a.setBalance(balance);
        a.setStatus(status);
        a.setCurrency("UAH");
        a.setAccountNumber("UA001");
        return a;
    }

    @Test
    @DisplayName("isActive повертає true для ACTIVE рахунку")
    void isActive_true_forActive() {
        assertThat(makeAccount(BigDecimal.ZERO, AccountStatus.ACTIVE).isActive()).isTrue();
    }

    @Test
    @DisplayName("isActive повертає false для BLOCKED рахунку")
    void isActive_false_forBlocked() {
        assertThat(makeAccount(BigDecimal.ZERO, AccountStatus.BLOCKED).isActive()).isFalse();
    }

    @Test
    @DisplayName("hasSufficientFunds true коли баланс >= суми")
    void hasSufficientFunds_true() {
        Account a = makeAccount(new BigDecimal("500.00"), AccountStatus.ACTIVE);
        assertThat(a.hasSufficientFunds(new BigDecimal("500.00"))).isTrue();
        assertThat(a.hasSufficientFunds(new BigDecimal("499.99"))).isTrue();
    }

    @Test
    @DisplayName("hasSufficientFunds false коли баланс < суми")
    void hasSufficientFunds_false() {
        Account a = makeAccount(new BigDecimal("100.00"), AccountStatus.ACTIVE);
        assertThat(a.hasSufficientFunds(new BigDecimal("100.01"))).isFalse();
    }

    @Test
    @DisplayName("credit збільшує баланс")
    void credit_increasesBalance() {
        Account a = makeAccount(new BigDecimal("1000.00"), AccountStatus.ACTIVE);
        a.credit(new BigDecimal("250.50"));
        assertThat(a.getBalance()).isEqualByComparingTo("1250.50");
    }

    @Test
    @DisplayName("debit зменшує баланс")
    void debit_decreasesBalance() {
        Account a = makeAccount(new BigDecimal("1000.00"), AccountStatus.ACTIVE);
        a.debit(new BigDecimal("300.00"));
        assertThat(a.getBalance()).isEqualByComparingTo("700.00");
    }
}
