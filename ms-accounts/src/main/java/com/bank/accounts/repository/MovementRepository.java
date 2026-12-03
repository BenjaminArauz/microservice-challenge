package com.bank.accounts.repository;

import com.bank.accounts.domain.Movement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MovementRepository extends JpaRepository<Movement, Long> {

    boolean existsByAccountId(Long accountId);

    Optional<Movement> findTopByAccountIdOrderByIdDesc(Long accountId);

    @Query("select m from Movement m join fetch m.account order by m.id desc")
    List<Movement> findAllWithAccount();
}
