package com.bank.accounts.mapper;

import com.bank.accounts.domain.Account;
import com.bank.accounts.dto.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class AccountMapper {

    public Account toEntity(AccountRequest r) {
        BigDecimal initial = r.initialBalance().setScale(2, RoundingMode.HALF_UP);
        Account a = new Account();
        a.setAccountNumber(r.accountNumber());
        a.setAccountType(r.accountType());
        a.setInitialBalance(initial);
        a.setCurrentBalance(initial);
        a.setStatus(r.status());
        a.setClientId(r.clientId());
        return a;
    }

    public void applyUpdate(Account a, AccountUpdateRequest r) {
        a.setAccountType(r.accountType());
        a.setStatus(r.status());
        a.setClientId(r.clientId());
    }

    public void applyPatch(Account a, AccountPatchRequest r) {
        if (r.accountType() != null) a.setAccountType(r.accountType());
        if (r.status() != null) a.setStatus(r.status());
        if (r.clientId() != null) a.setClientId(r.clientId());
    }

    public AccountResponse toResponse(Account a) {
        return new AccountResponse(
                a.getId(), a.getAccountNumber(), a.getAccountType(),
                a.getInitialBalance(), a.getCurrentBalance(), a.getStatus(), a.getClientId());
    }
}
