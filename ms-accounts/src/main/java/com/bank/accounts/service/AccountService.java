package com.bank.accounts.service;

import com.bank.accounts.dto.*;

import java.util.List;

public interface AccountService {

    AccountResponse create(AccountRequest request);

    List<AccountResponse> findAll(Long clientId);

    AccountResponse findById(Long id);

    AccountResponse update(Long id, AccountUpdateRequest request);

    AccountResponse patch(Long id, AccountPatchRequest request);

    void delete(Long id);
}
