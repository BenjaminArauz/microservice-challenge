package com.bank.accounts.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movement")
@Getter
@Setter
public class Movement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "movement_date", nullable = false)
    private LocalDateTime date;

    @Column(name = "movement_type", nullable = false, length = 20)
    private String movementType;

    @Column(name = "movement_value", nullable = false, precision = 19, scale = 2)
    private BigDecimal value;

    // Saldo disponible de la cuenta DESPUÉS de aplicar este movimiento
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;
}