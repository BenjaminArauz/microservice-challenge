package com.bank.clients.mapper;

import com.bank.clients.domain.Client;
import com.bank.clients.dto.ClientPatchRequest;
import com.bank.clients.dto.ClientRequest;
import com.bank.clients.dto.ClientResponse;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public Client toEntity(ClientRequest r) {
        Client c = new Client();
        updateEntity(c, r);
        return c;
    }

    // La contraseña se codifica en el servicio, no aquí.
    public void updateEntity(Client c, ClientRequest r) {
        c.setName(r.name());
        c.setGender(r.gender());
        c.setAge(r.age());
        c.setIdentification(r.identification());
        c.setAddress(r.address());
        c.setPhone(r.phone());
        c.setClientId(r.clientId());
        c.setStatus(r.status());
    }

    public void applyPatch(Client c, ClientPatchRequest r) {
        if (r.name() != null) c.setName(r.name());
        if (r.gender() != null) c.setGender(r.gender());
        if (r.age() != null) c.setAge(r.age());
        if (r.address() != null) c.setAddress(r.address());
        if (r.phone() != null) c.setPhone(r.phone());
        if (r.status() != null) c.setStatus(r.status());
    }

    public ClientResponse toResponse(Client c) {
        return new ClientResponse(
                c.getId(), c.getName(), c.getGender(), c.getAge(),
                c.getIdentification(), c.getAddress(), c.getPhone(),
                c.getClientId(), c.getStatus());
    }
}
