package com.skillforge.enrollmentservice.client;

import java.util.UUID;

public record CourseSummary(
        UUID id,
        boolean published
) {
}
