package com.skillforge.courseservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "skillforge.exchange";
    public static final String QUEUE = "course.enrollment.queue";
    public static final String ROUTING_KEY = "enrollment.created";

    @Bean
    DirectExchange skillForgeExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    Queue enrollmentQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    Binding enrollmentBinding(
            Queue enrollmentQueue,
            DirectExchange skillForgeExchange
    ) {
        return BindingBuilder
                .bind(enrollmentQueue)
                .to(skillForgeExchange)
                .with(ROUTING_KEY);
    }

    @Bean
    MessageConverter rabbitMessageConverter() {
        return new JacksonJsonMessageConverter(
                "com.skillforge.contracts.messaging"
        );
    }
}
