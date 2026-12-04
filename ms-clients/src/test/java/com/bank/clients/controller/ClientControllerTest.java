package com.bank.clients.controller;

import com.bank.clients.dto.ClientRequest;
import com.bank.clients.dto.ClientResponse;
import com.bank.clients.exception.ResourceNotFoundException;
import com.bank.clients.service.ClientService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClientController.class)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClientService service;

    @Test
    @DisplayName("POST /clientes crea el cliente y responde 201 sin exponer la contraseña")
    void createClientReturns201() throws Exception {
        ClientResponse response = new ClientResponse(
                1L, "Jose Lema", "Masculino", 35, "1700000001",
                "Otavalo sn y principal", "098254785", "jlema", true);
        when(service.create(any(ClientRequest.class))).thenReturn(response);

        String body = """
                {"name":"Jose Lema","gender":"Masculino","age":35,"identification":"1700000001",
                 "address":"Otavalo sn y principal","phone":"098254785",
                 "clientId":"jlema","password":"1234","status":true}
                """;

        mockMvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.clientId").value("jlema"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("GET /clientes/{id} responde 404 con mensaje cuando el cliente no existe")
    void getClientNotFoundReturns404() throws Exception {
        when(service.findById(99L))
                .thenThrow(new ResourceNotFoundException("Cliente no encontrado con id: 99"));

        mockMvc.perform(get("/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cliente no encontrado con id: 99"));
    }
}
