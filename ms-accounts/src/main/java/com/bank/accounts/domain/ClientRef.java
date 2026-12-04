package com.bank.accounts.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "client_ref")
@Getter
@Setter
public class ClientRef {

    // Mismo id que el cliente en ms-clients (no se autogenera)
    @Id
    private Long id;

    @Column(name = "client_code", nullable = false, length = 30)
    private String clientCode;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private Boolean status;
}
