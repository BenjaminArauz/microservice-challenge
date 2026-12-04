package com.bank.accounts.service.impl;

import com.bank.accounts.domain.Account;
import com.bank.accounts.domain.ClientRef;
import com.bank.accounts.dto.*;
import com.bank.accounts.exception.BusinessRuleException;
import com.bank.accounts.exception.DuplicateResourceException;
import com.bank.accounts.exception.ResourceNotFoundException;
import com.bank.accounts.mapper.AccountMapper;
import com.bank.accounts.repository.AccountRepository;
import com.bank.accounts.repository.ClientRefRepository;
import com.bank.accounts.repository.MovementRepository;
import com.bank.accounts.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final MovementRepository movementRepository;
    private final ClientRefRepository clientRefRepository;
    private final AccountMapper mapper;

    @Override
    @Transactional
    public AccountResponse create(AccountRequest request) {
        if (accountRepository.existsByAccountNumber(request.accountNumber())) {
            throw new DuplicateResourceException("Ya existe una cuenta con el número: " + request.accountNumber());
        }
        validateClient(request.clientId());
        return mapper.toResponse(accountRepository.save(mapper.toEntity(request)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> findAll(Long clientId) {
        List<Account> accounts = (clientId == null)
                ? accountRepository.findAll()
                : accountRepository.findByClientId(clientId);
        return accounts.stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    @Override
    @Transactional
    public AccountResponse update(Long id, AccountUpdateRequest request) {
        Account account = getOrThrow(id);
        if (!request.clientId().equals(account.getClientId())) {
            validateClient(request.clientId());
        }
        mapper.applyUpdate(account, request);
        return mapper.toResponse(accountRepository.save(account));
    }

    @Override
    @Transactional
    public AccountResponse patch(Long id, AccountPatchRequest request) {
        Account account = getOrThrow(id);
        if (request.clientId() != null && !request.clientId().equals(account.getClientId())) {
            validateClient(request.clientId());
        }
        mapper.applyPatch(account, request);
        return mapper.toResponse(accountRepository.save(account));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Account account = getOrThrow(id);
        if (movementRepository.existsByAccountId(id)) {
            throw new BusinessRuleException("No se puede eliminar una cuenta que tiene movimientos registrados");
        }
        accountRepository.delete(account);
    }

    private Account getOrThrow(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con id: " + id));
    }

    private void validateClient(Long clientId) {
        ClientRef client = clientRefRepository.findById(clientId)
                .orElseThrow(() -> new BusinessRuleException("El cliente con id " + clientId + " no existe"));
        if (!client.getStatus()) {
            throw new BusinessRuleException("El cliente " + client.getName() + " está inactivo");
        }
    }
}
