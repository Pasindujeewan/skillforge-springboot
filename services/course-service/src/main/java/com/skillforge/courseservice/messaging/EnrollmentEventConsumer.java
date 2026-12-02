package com.skillforge.courseservice.messaging;

import com.skillforge.contracts.messaging.StudentEnrolledEvent;
import com.skillforge.courseservice.config.RabbitMQConfig;
import com.skillforge.courseservice.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EnrollmentEventConsumer {

    private final CourseService courseService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void handleEnrollment(StudentEnrolledEvent event) {
        courseService.recordEnrollment(event);
    }
}
