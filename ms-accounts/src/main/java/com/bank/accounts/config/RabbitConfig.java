package com.bank.accounts.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String CLIENT_EXCHANGE = "bank.clients.exchange";
    public static final String CLIENT_QUEUE = "accounts.client-events.queue";
    public static final String CLIENT_DLQ = "accounts.client-events.dlq";
    public static final String CLIENT_ROUTING_KEY = "client.*";

    @Bean
    public TopicExchange clientExchange() {
        return new TopicExchange(CLIENT_EXCHANGE);
    }

    @Bean
    public Queue clientQueue() {
        return QueueBuilder.durable(CLIENT_QUEUE)
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", CLIENT_DLQ)
                .build();
    }

    @Bean
    public Queue clientDeadLetterQueue() {
        return QueueBuilder.durable(CLIENT_DLQ).build();
    }

    @Bean
    public Binding clientBinding() {
        return BindingBuilder.bind(clientQueue()).to(clientExchange()).with(CLIENT_ROUTING_KEY);
    }

    @Bean
    public JacksonJsonMessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
