package com.bank.clients.service;

import com.bank.clients.dto.ClientPatchRequest;
import com.bank.clients.dto.ClientRequest;
import com.bank.clients.dto.ClientResponse;

import java.util.List;

public interface ClientService {

    ClientResponse create(ClientRequest request);

    List<ClientResponse> findAll();

    ClientResponse findById(Long id);

    ClientResponse update(Long id, ClientRequest request);

    ClientResponse patch(Long id, ClientPatchRequest request);

    void delete(Long id);
}