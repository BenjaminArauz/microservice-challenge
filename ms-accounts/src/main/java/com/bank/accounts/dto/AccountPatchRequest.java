package com.bank.accounts.dto;

import jakarta.validation.constraints.Size;

public record AccountPatchRequest(
        @Size(min = 1, max = 20) String accountType,
        Boolean status,
        Long clientId) {
}
