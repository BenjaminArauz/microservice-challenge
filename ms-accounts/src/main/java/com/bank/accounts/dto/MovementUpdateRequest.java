package com.bank.accounts.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record MovementUpdateRequest(@NotNull BigDecimal value) {
}