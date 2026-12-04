package com.bank.accounts.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record ReportMovement(
        @JsonProperty("Fecha") String date,
        @JsonProperty("Cliente") String client,
        @JsonProperty("Numero Cuenta") String accountNumber,
        @JsonProperty("Tipo") String accountType,
        @JsonProperty("Saldo Inicial") BigDecimal initialBalance,
        @JsonProperty("Estado") Boolean status,
        @JsonProperty("Movimiento") BigDecimal value,
        @JsonProperty("Saldo Disponible") BigDecimal balance) {
}
