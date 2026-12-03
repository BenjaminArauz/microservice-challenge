package com.bank.clients.dto;

public record ClientResponse(
        Long id,
        String name,
        String gender,
        Integer age,
        String identification,
        String address,
        String phone,
        String clientId,
        Boolean status) {
}
