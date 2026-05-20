package com.wallet.dto;

import com.wallet.model.enums.Category;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class DepositWithdrawDto {
    @NotNull(message = "Сума обов'язкова")
    @DecimalMin(value = "0.01", message = "Сума повинна бути більше 0")
    private BigDecimal amount;

    private String description;
    private Category category = Category.OTHER;

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
}
