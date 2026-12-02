package com.skillforge.enrollmentservice.messaging;

import com.skillforge.contracts.messaging.StudentEnrolledEvent;
import com.skillforge.enrollmentservice.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class EnrollmentEventPublisher {

    private static final String ROUTING_KEY = "enrollment.created";

    private final RabbitTemplate rabbitTemplate;

    public EnrollmentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(StudentEnrolledEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                ROUTING_KEY,
                event
        );
    }
}
