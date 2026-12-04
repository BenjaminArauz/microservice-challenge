package com.bank.accounts.repository;

import com.bank.accounts.domain.ClientRef;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRefRepository extends JpaRepository<ClientRef, Long> {
}
