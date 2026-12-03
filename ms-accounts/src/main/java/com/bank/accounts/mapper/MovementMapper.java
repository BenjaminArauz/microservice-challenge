package com.bank.accounts.mapper;

import com.bank.accounts.domain.Movement;
import com.bank.accounts.dto.MovementResponse;
import org.springframework.stereotype.Component;

@Component
public class MovementMapper {

    public MovementResponse toResponse(Movement m) {
        return new MovementResponse(
                m.getId(), m.getDate(), m.getMovementType(), m.getValue(),
                m.getBalance(), m.getAccount().getAccountNumber());
    }
}
