package com.skillforge.enrollmentservice.config;

import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "skillforge.exchange";

    @Bean
    DirectExchange skillForgeExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    MessageConverter rabbitMessageConverter() {
        return new JacksonJsonMessageConverter(
                "com.skillforge.contracts.messaging"
        );
    }
}
