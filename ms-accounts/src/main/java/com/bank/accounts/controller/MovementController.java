package com.bank.accounts.controller;

import com.bank.accounts.dto.MovementRequest;
import com.bank.accounts.dto.MovementResponse;
import com.bank.accounts.dto.MovementUpdateRequest;
import com.bank.accounts.service.MovementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovementController {

    private final MovementService service;

    @GetMapping
    public List<MovementResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public MovementResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<MovementResponse> create(@Valid @RequestBody MovementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    public MovementResponse update(@PathVariable Long id, @Valid @RequestBody MovementUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
