package com.skillforge.enrollmentservice.dto;

import com.skillforge.enrollmentservice.entity.EnrollmentStatus;

import java.util.UUID;

public record EnrollmentStatusResponse(
        UUID courseId,
        boolean enrolled,
        EnrollmentStatus status
) {
}
