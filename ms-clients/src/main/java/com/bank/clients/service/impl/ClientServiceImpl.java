package com.bank.clients.service.impl;

import com.bank.clients.domain.Client;
import com.bank.clients.dto.ClientPatchRequest;
import com.bank.clients.dto.ClientRequest;
import com.bank.clients.dto.ClientResponse;
import com.bank.clients.exception.DuplicateResourceException;
import com.bank.clients.exception.ResourceNotFoundException;
import com.bank.clients.mapper.ClientMapper;
import com.bank.clients.messaging.ClientEventPublisher;
import com.bank.clients.repository.ClientRepository;
import com.bank.clients.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository repository;
    private final ClientMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final ClientEventPublisher eventPublisher;

    @Override
    @Transactional
    public ClientResponse create(ClientRequest request) {
        if (repository.existsByClientId(request.clientId())) {
            throw new DuplicateResourceException("Ya existe un cliente con el clientId: " + request.clientId());
        }
        if (repository.existsByIdentification(request.identification())) {
            throw new DuplicateResourceException("Ya existe una persona con la identificación: " + request.identification());
        }
        Client client = mapper.toEntity(request);
        client.setPassword(passwordEncoder.encode(request.password()));
        Client saved = repository.save(client);
        eventPublisher.publish("CREATED", saved);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponse> findAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponse findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    @Override
    @Transactional
    public ClientResponse update(Long id, ClientRequest request) {
        Client client = getOrThrow(id);

        if (!client.getClientId().equals(request.clientId())
                && repository.existsByClientId(request.clientId())) {
            throw new DuplicateResourceException("Ya existe un cliente con el clientId: " + request.clientId());
        }
        if (!client.getIdentification().equals(request.identification())
                && repository.existsByIdentification(request.identification())) {
            throw new DuplicateResourceException("Ya existe una persona con la identificación: " + request.identification());
        }

        mapper.updateEntity(client, request);
        client.setPassword(passwordEncoder.encode(request.password()));
        Client saved = repository.save(client);
        eventPublisher.publish("UPDATED", saved);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ClientResponse patch(Long id, ClientPatchRequest request) {
        Client client = getOrThrow(id);
        mapper.applyPatch(client, request);
        if (request.password() != null) {
            client.setPassword(passwordEncoder.encode(request.password()));
        }
        Client saved = repository.save(client);
        eventPublisher.publish("UPDATED", saved);
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Client client = getOrThrow(id);
        repository.delete(client);
        eventPublisher.publish("DELETED", client);
    }

    private Client getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + id));
    }
}
