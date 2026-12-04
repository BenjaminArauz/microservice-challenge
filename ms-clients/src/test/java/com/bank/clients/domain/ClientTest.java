package com.bank.clients.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ClientTest {

    @Test
    @DisplayName("Un cliente es una persona y conserva sus datos personales y de cliente")
    void clientIsAPersonAndKeepsItsData() {
        Client client = new Client();
        client.setName("Jose Lema");
        client.setGender("Masculino");
        client.setAge(35);
        client.setIdentification("1700000001");
        client.setAddress("Otavalo sn y principal");
        client.setPhone("098254785");
        client.setClientId("jlema");
        client.setPassword("hash");
        client.setStatus(true);

        assertThat(client).isInstanceOf(Person.class);
        assertThat(client.getName()).isEqualTo("Jose Lema");
        assertThat(client.getIdentification()).isEqualTo("1700000001");
        assertThat(client.getClientId()).isEqualTo("jlema");
        assertThat(client.isActive()).isTrue();
    }

    @Test
    @DisplayName("Un cliente se puede desactivar y volver a activar")
    void clientCanBeDeactivatedAndReactivated() {
        Client client = new Client();
        client.activate();
        assertThat(client.isActive()).isTrue();

        client.deactivate();
        assertThat(client.isActive()).isFalse();
        assertThat(client.getStatus()).isFalse();

        client.activate();
        assertThat(client.isActive()).isTrue();
    }

    @Test
    @DisplayName("Un cliente sin estado definido se considera inactivo")
    void clientWithoutStatusIsNotActive() {
        Client client = new Client();

        assertThat(client.isActive()).isFalse();
    }
}
