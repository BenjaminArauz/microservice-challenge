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
    public ReportResponse accountStatement(
            @RequestParam(value = "fecha", required = false) String fecha,
            @RequestParam(value = "fechaDesde", required = false) String fechaDesde,
            @RequestParam(value = "fechaHasta", required = false) String fechaHasta,
            @RequestParam("clienteId") Long clientId) {

        LocalDate from;
        LocalDate to;

        if (fechaDesde != null || fechaHasta != null) {
            if (fechaDesde == null || fechaHasta == null) {
                throw new BadRequestException("Debe enviar 'fechaDesde' y 'fechaHasta' juntas");
            }
            from = parseDate(fechaDesde);
            to = parseDate(fechaHasta);
        } else if (fecha != null) {
            String[] parts = fecha.split(",");
            if (parts.length != 2) {
                throw new BadRequestException("El parámetro 'fecha' debe tener el formato yyyy-MM-dd,yyyy-MM-dd");
            }
            from = parseDate(parts[0]);
            to = parseDate(parts[1]);
        } else {
            throw new BadRequestException(
                    "Debe enviar 'fechaDesde' y 'fechaHasta' (o 'fecha' con el rango 'inicio,fin')");
        }

        if (from.isAfter(to)) {
            throw new BadRequestException("La fecha inicial no puede ser posterior a la fecha final");
        }
        return service.accountStatement(clientId, from, to);
    }

    private LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw new BadRequestException("Formato de fecha inválido (use yyyy-MM-dd): " + value);
        }
    }
}
