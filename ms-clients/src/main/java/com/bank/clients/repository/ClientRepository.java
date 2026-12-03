package com.bank.clients.repository;

import com.bank.clients.domain.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {

    boolean existsByClientId(String clientId);

    boolean existsByIdentification(String identification);
}
