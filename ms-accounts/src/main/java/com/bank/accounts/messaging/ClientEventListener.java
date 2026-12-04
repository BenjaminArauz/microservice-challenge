package com.bank.accounts.messaging;

import com.bank.accounts.config.RabbitConfig;
import com.bank.accounts.domain.ClientRef;
import com.bank.accounts.repository.ClientRefRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClientEventListener {

    private final ClientRefRepository repository;

    @RabbitListener(queues = RabbitConfig.CLIENT_QUEUE)
    @Transactional
    public void onClientEvent(ClientEvent event) {
        log.info("Evento recibido: {}", event);

        if ("DELETED".equals(event.type())) {
            // Se conserva la copia (para reportes históricos) pero se marca inactiva
            repository.findById(event.id()).ifPresent(ref -> ref.setStatus(false));
            return;
        }

        // CREATED / UPDATED: crear o actualizar (idempotente)
        ClientRef ref = repository.findById(event.id()).orElseGet(ClientRef::new);
        ref.setId(event.id());
        ref.setClientCode(event.clientId());
        ref.setName(event.name());
        ref.setStatus(event.status());
        repository.save(ref);
    }
}
