package com.bank.accounts.dto;

import jakarta.validation.constraints.*;

public record AccountUpdateRequest(
        @NotBlank @Size(max = 20) String accountType,
        @NotNull Boolean status,
        @NotNull Long clientId) {
}
