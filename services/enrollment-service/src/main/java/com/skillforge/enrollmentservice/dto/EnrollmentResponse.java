package com.skillforge.enrollmentservice.dto;

import com.skillforge.enrollmentservice.entity.Enrollment;
import com.skillforge.enrollmentservice.entity.EnrollmentStatus;

import java.time.Instant;
import java.util.UUID;

public record EnrollmentResponse(
        UUID id,
        Long studentId,
        UUID courseId,
        EnrollmentStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static EnrollmentResponse from(Enrollment enrollment) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStudentId(),
                enrollment.getCourseId(),
                enrollment.getStatus(),
                enrollment.getCreatedAt(),
                enrollment.getUpdatedAt()
        );
    }
}
