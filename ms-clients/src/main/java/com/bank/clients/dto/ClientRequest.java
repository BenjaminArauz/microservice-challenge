package com.bank.clients.dto;

import jakarta.validation.constraints.*;

public record ClientRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 20) String gender,
        @NotNull @Min(0) @Max(120) Integer age,
        @NotBlank @Size(max = 20) String identification,
        @NotBlank @Size(max = 200) String address,
        @NotBlank @Size(max = 20) String phone,
        @NotBlank @Size(max = 30) String clientId,
        @NotBlank @Size(min = 4, max = 60) String password,
        @NotNull Boolean status) {
}
