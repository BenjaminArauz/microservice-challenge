package com.bank.clients.dto;

import jakarta.validation.constraints.*;

public record ClientPatchRequest(
        @Size(min = 1, max = 100) String name,
        @Size(min = 1, max = 20) String gender,
        @Min(0) @Max(120) Integer age,
        @Size(min = 1, max = 200) String address,
        @Size(min = 1, max = 20) String phone,
        @Size(min = 4, max = 60) String password,
        Boolean status) {
}
