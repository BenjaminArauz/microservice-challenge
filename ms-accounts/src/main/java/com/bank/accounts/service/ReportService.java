package com.bank.accounts.service;

import com.bank.accounts.dto.ReportResponse;

import java.time.LocalDate;

public interface ReportService {

    ReportResponse accountStatement(Long clientId, LocalDate from, LocalDate to);
}
