package com.bank.accounts.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovementResponse(
        Long id,
        LocalDateTime date,
        String movementType,
        BigDecimal value,
        BigDecimal balance,
        String accountNumber) {
}
