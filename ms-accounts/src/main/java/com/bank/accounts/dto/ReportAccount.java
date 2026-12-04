package com.bank.accounts.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record ReportAccount(
        @JsonProperty("numeroCuenta") String accountNumber,
        @JsonProperty("tipo") String accountType,
        @JsonProperty("saldoInicial") BigDecimal initialBalance,
        @JsonProperty("saldoDisponible") BigDecimal currentBalance,
        @JsonProperty("estado") Boolean status) {
}
