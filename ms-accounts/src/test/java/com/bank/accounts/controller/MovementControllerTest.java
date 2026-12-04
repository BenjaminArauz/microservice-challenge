package com.bank.accounts.controller;

import com.bank.accounts.dto.MovementRequest;
import com.bank.accounts.dto.MovementResponse;
import com.bank.accounts.exception.InsufficientBalanceException;
import com.bank.accounts.service.MovementService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovementController.class)
class MovementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovementService service;

    @Test
    @DisplayName("POST /movimientos registra un depósito y responde 201 con el nuevo saldo")
    void createDepositReturns201() throws Exception {
        MovementResponse response = new MovementResponse(
                1L, LocalDateTime.now(), "Deposito",
                new BigDecimal("600.00"), new BigDecimal("700.00"), "225487");
        when(service.create(any(MovementRequest.class))).thenReturn(response);

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountNumber\":\"225487\",\"value\":600}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.movementType").value("Deposito"))
                .andExpect(jsonPath("$.balance").value(700.0));
    }

    @Test
    @DisplayName("POST /movimientos responde 422 'Saldo no disponible' cuando el retiro excede el saldo")
    void withdrawalWithoutBalanceReturns422() throws Exception {
        when(service.create(any(MovementRequest.class))).thenThrow(new InsufficientBalanceException());

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountNumber\":\"225487\",\"value\":-5000}"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.message").value("Saldo no disponible"));
    }
}
