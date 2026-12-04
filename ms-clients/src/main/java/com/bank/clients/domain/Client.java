package com.bank.clients.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "client")
@PrimaryKeyJoinColumn(name = "person_id")
@Getter
@Setter
public class Client extends Person {

    @Column(name = "client_id", nullable = false, unique = true, length = 30)
    private String clientId;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private Boolean status;

    public void activate() {
        this.status = true;
    }

    public void deactivate() {
        this.status = false;
    }

    public boolean isActive() {
        return Boolean.TRUE.equals(status);
    }
}