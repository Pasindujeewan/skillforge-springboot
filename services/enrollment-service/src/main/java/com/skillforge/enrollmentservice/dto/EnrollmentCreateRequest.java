package com.skillforge.enrollmentservice.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record EnrollmentCreateRequest(
        @NotNull
        UUID courseId
) {
}
