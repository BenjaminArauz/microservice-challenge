package com.bank.accounts.integration;

import com.bank.accounts.domain.ClientRef;
import com.bank.accounts.repository.ClientRefRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AccountMovementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRefRepository clientRefRepository;

    @Test
    @DisplayName("Flujo completo: cuenta, depósito, retiro rechazado por saldo y reporte")
    void accountFlowWithBalanceRulesAndReport() throws Exception {
        // Cliente sincronizado (en producción llega por evento de RabbitMQ)
        ClientRef client = new ClientRef();
        client.setId(2L);
        client.setClientCode("mmontalvo");
        client.setName("Marianela Montalvo");
        client.setStatus(true);
        clientRefRepository.save(client);

        // 1. Crear la cuenta con saldo inicial 100
        mockMvc.perform(post("/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"accountNumber":"225487","accountType":"Corriente",
                                 "initialBalance":100,"status":true,"clientId":2}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.currentBalance").value(100.0));

        // 2. Depósito de 600 -> saldo 700 (F2)
        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountNumber\":\"225487\",\"value\":600}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.movementType").value("Deposito"))
                .andExpect(jsonPath("$.balance").value(700.0));

        // 3. Retiro de 800 -> rechazado (F3)
        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountNumber\":\"225487\",\"value\":-800}"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.message").value("Saldo no disponible"));

        // 4. El saldo no cambió por el retiro rechazado
        mockMvc.perform(get("/cuentas").param("clientId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].currentBalance").value(700.0));

        // 5. Reporte de estado de cuenta (F4)
        String today = LocalDate.now().toString();
        mockMvc.perform(get("/reportes")
                        .param("fechaDesde", today)
                        .param("fechaHasta", today)
                        .param("clienteId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cliente").value("Marianela Montalvo"))
                .andExpect(jsonPath("$.cuentas.length()").value(1))
                .andExpect(jsonPath("$.movimientos.length()").value(1))
                .andExpect(jsonPath("$.movimientos[0]['Numero Cuenta']").value("225487"))
                .andExpect(jsonPath("$.movimientos[0]['Saldo Disponible']").value(700.0));
    }
}
