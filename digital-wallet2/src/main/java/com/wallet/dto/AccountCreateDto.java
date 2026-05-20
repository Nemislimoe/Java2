package com.wallet.dto;

import com.wallet.model.enums.AccountType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class AccountCreateDto {
    @NotNull(message = "Тип рахунку обов'язковий")
    private AccountType type;

    @Pattern(regexp = "UAH|USD|EUR", message = "Валюта: UAH, USD або EUR")
    private String currency = "UAH";

    public AccountType getType() { return type; }
    public void setType(AccountType type) { this.type = type; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
