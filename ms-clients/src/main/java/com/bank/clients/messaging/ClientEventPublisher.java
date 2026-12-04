package com.bank.clients.messaging;

import com.bank.clients.config.RabbitConfig;
import com.bank.clients.domain.Client;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClientEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publish(String type, Client client) {
        ClientEvent event = new ClientEvent(
                type, client.getId(), client.getClientId(), client.getName(), client.getStatus());
        String routingKey = "client." + type.toLowerCase();

        // Publica solo si la transacción de BD se confirmó (commit)
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send(routingKey, event);
                }
            });
        } else {
            send(routingKey, event);
        }
    }

    private void send(String routingKey, ClientEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.CLIENT_EXCHANGE, routingKey, event);
            log.info("Evento publicado: {} -> {}", routingKey, event);
        } catch (Exception ex) {
            // El cliente ya quedó guardado; no se revierte por un fallo del broker
            log.error("No se pudo publicar el evento {}: {}", event, ex.getMessage());
        }
    }
}
