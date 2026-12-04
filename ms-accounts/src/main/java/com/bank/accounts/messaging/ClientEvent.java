package com.bank.accounts.messaging;

public record ClientEvent(
        String type,
        Long id,
        String clientId,
        String name,
        Boolean status) {
}
