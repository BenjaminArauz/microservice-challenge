package com.bank.accounts.service;

import com.bank.accounts.dto.MovementRequest;
import com.bank.accounts.dto.MovementResponse;
import com.bank.accounts.dto.MovementUpdateRequest;

import java.util.List;

public interface MovementService {

    MovementResponse create(MovementRequest request);

    List<MovementResponse> findAll();

    MovementResponse findById(Long id);

    MovementResponse update(Long id, MovementUpdateRequest request);

    void delete(Long id);
}
