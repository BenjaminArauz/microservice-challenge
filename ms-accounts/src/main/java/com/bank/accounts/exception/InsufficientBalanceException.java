package com.bank.accounts.exception;

public class InsufficientBalanceException extends BusinessRuleException {
    public InsufficientBalanceException() {
        super("Saldo no disponible");
    }
}
