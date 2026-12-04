package com.bank.accounts.service.impl;

import com.bank.accounts.domain.ClientRef;
import com.bank.accounts.dto.ReportAccount;
import com.bank.accounts.dto.ReportMovement;
import com.bank.accounts.dto.ReportResponse;
import com.bank.accounts.exception.ResourceNotFoundException;
import com.bank.accounts.repository.AccountRepository;
import com.bank.accounts.repository.ClientRefRepository;
import com.bank.accounts.repository.MovementRepository;
import com.bank.accounts.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("d/M/yyyy");

    private final ClientRefRepository clientRefRepository;
    private final AccountRepository accountRepository;
    private final MovementRepository movementRepository;

    @Override
    @Transactional(readOnly = true)
    public ReportResponse accountStatement(Long clientId, LocalDate from, LocalDate to) {
        ClientRef client = clientRefRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + clientId));

        List<ReportAccount> accounts = accountRepository.findByClientId(clientId).stream()
                .map(a -> new ReportAccount(
                        a.getAccountNumber(), a.getAccountType(),
                        a.getInitialBalance(), a.getCurrentBalance(), a.getStatus()))
                .toList();

        // [from 00:00, to+1 día 00:00) para incluir todo el último día
        List<ReportMovement> movements = movementRepository
                .findByClientAndDateRange(clientId, from.atStartOfDay(), to.plusDays(1).atStartOfDay())
                .stream()
                .map(m -> new ReportMovement(
                        m.getDate().format(DATE_FORMAT),
                        client.getName(),
                        m.getAccount().getAccountNumber(),
                        m.getAccount().getAccountType(),
                        m.getAccount().getInitialBalance(),
                        m.getAccount().getStatus(),
                        m.getValue(),
                        m.getBalance()))
                .toList();

        return new ReportResponse(client.getName(), clientId, from, to, accounts, movements);
    }
}
