package com.bank.accounts.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.util.List;

public record ReportResponse(
        @JsonProperty("cliente") String client,
        @JsonProperty("clienteId") Long clientId,
        @JsonProperty("fechaInicio") LocalDate startDate,
        @JsonProperty("fechaFin") LocalDate endDate,
        @JsonProperty("cuentas") List<ReportAccount> accounts,
        @JsonProperty("movimientos") List<ReportMovement> movements) {
}
