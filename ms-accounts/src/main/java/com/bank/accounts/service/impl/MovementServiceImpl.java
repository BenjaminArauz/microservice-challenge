package com.bank.accounts.service.impl;

import com.bank.accounts.domain.Account;
import com.bank.accounts.domain.Movement;
import com.bank.accounts.dto.MovementRequest;
import com.bank.accounts.dto.MovementResponse;
import com.bank.accounts.dto.MovementUpdateRequest;
import com.bank.accounts.exception.BusinessRuleException;
import com.bank.accounts.exception.InsufficientBalanceException;
import com.bank.accounts.exception.ResourceNotFoundException;
import com.bank.accounts.mapper.MovementMapper;
import com.bank.accounts.repository.AccountRepository;
import com.bank.accounts.repository.MovementRepository;
import com.bank.accounts.service.MovementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovementServiceImpl implements MovementService {

    private static final String DEPOSIT = "Deposito";
    private static final String WITHDRAWAL = "Retiro";

    private final MovementRepository movementRepository;
    private final AccountRepository accountRepository;
    private final MovementMapper mapper;

    @Override
    @Transactional
    public MovementResponse create(MovementRequest request) {
        BigDecimal value = normalize(request.value());

        Account account = accountRepository.findByAccountNumberForUpdate(request.accountNumber())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuenta no encontrada con número: " + request.accountNumber()));

        if (!account.getStatus()) {
            throw new BusinessRuleException("La cuenta " + account.getAccountNumber() + " está inactiva");
        }

        BigDecimal newBalance = applyToBalance(account.getCurrentBalance(), value);
        account.setCurrentBalance(newBalance);

        Movement movement = new Movement();
        movement.setDate(LocalDateTime.now());
        movement.setMovementType(typeOf(value));
        movement.setValue(value);
        movement.setBalance(newBalance);
        movement.setAccount(account);

        return mapper.toResponse(movementRepository.save(movement));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovementResponse> findAll() {
        return movementRepository.findAllWithAccount().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MovementResponse findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    @Override
    @Transactional
    public MovementResponse update(Long id, MovementUpdateRequest request) {
        BigDecimal value = normalize(request.value());
        Movement movement = getOrThrow(id);
        Account account = lockAccountOf(movement);
        ensureLatest(movement, account);

        BigDecimal previousBalance = movement.getBalance().subtract(movement.getValue());
        BigDecimal newBalance = applyToBalance(previousBalance, value);

        movement.setValue(value);
        movement.setMovementType(typeOf(value));
        movement.setBalance(newBalance);
        account.setCurrentBalance(newBalance);

        return mapper.toResponse(movement);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Movement movement = getOrThrow(id);
        Account account = lockAccountOf(movement);
        ensureLatest(movement, account);

        account.setCurrentBalance(movement.getBalance().subtract(movement.getValue()));
        movementRepository.delete(movement);
    }

    // ---------- helpers ----------

    private BigDecimal normalize(BigDecimal value) {
        BigDecimal scaled = value.setScale(2, RoundingMode.HALF_UP);
        if (scaled.signum() == 0) {
            throw new BusinessRuleException("El valor del movimiento no puede ser cero");
        }
        return scaled;
    }

    // F2 + F3: aplica el movimiento y rechaza si el saldo quedaría negativo
    private BigDecimal applyToBalance(BigDecimal currentBalance, BigDecimal value) {
        BigDecimal newBalance = currentBalance.add(value);
        if (newBalance.signum() < 0) {
            throw new InsufficientBalanceException();
        }
        return newBalance;
    }

    private String typeOf(BigDecimal value) {
        return value.signum() > 0 ? DEPOSIT : WITHDRAWAL;
    }

    private Movement getOrThrow(Long id) {
        return movementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con id: " + id));
    }

    private Account lockAccountOf(Movement movement) {
        Long accountId = movement.getAccount().getId();
        return accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con id: " + accountId));
    }

    private void ensureLatest(Movement movement, Account account) {
        Long latestId = movementRepository.findTopByAccountIdOrderByIdDesc(account.getId())
                .map(Movement::getId)
                .orElse(null);
        if (!movement.getId().equals(latestId)) {
            throw new BusinessRuleException(
                    "Solo se puede modificar o eliminar el último movimiento de la cuenta");
        }
    }
}
