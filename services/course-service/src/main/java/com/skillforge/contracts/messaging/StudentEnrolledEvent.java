package com.skillforge.contracts.messaging;

import java.time.Instant;
import java.util.UUID;

public record StudentEnrolledEvent(
        UUID eventId,
        UUID enrollmentId,
        Long studentId,
        UUID courseId,
        Instant enrolledAt
) {
}
