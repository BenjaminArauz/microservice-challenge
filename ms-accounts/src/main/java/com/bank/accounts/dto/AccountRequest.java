package com.bank.accounts.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AccountRequest(
        @NotBlank @Size(max = 20) String accountNumber,
        @NotBlank @Size(max = 20) String accountType,
        @NotNull @DecimalMin("0.00") BigDecimal initialBalance,
        @NotNull Boolean status,
        @NotNull Long clientId) {
}
