package com.bank.accounts.controller;

import com.bank.accounts.dto.ReportResponse;
import com.bank.accounts.exception.BadRequestException;
import com.bank.accounts.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService service;

    @GetMapping
    public ReportResponse accountStatement(@RequestParam("fecha") String fecha,
                                           @RequestParam("clienteId") Long clientId) {
        String[] parts = fecha.split(",");
        if (parts.length != 2) {
            throw new BadRequestException("El parámetro 'fecha' debe tener el formato yyyy-MM-dd,yyyy-MM-dd");
        }
        LocalDate from;
        LocalDate to;
        try {
            from = LocalDate.parse(parts[0].trim());
            to = LocalDate.parse(parts[1].trim());
        } catch (DateTimeParseException ex) {
            throw new BadRequestException("Formato de fecha inválido. Use yyyy-MM-dd,yyyy-MM-dd");
        }
        if (from.isAfter(to)) {
            throw new BadRequestException("La fecha inicial no puede ser posterior a la fecha final");
        }
        return service.accountStatement(clientId, from, to);
    }
}
