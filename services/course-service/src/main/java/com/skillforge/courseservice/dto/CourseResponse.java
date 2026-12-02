package com.skillforge.courseservice.dto;

import com.skillforge.courseservice.entity.Course;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CourseResponse(
        UUID id,
        Long instructorId,
        String title,
        String description,
        BigDecimal price,
        int enrolledCount,
        boolean published,
        Instant createdAt,
        Instant updatedAt
) {
    public static CourseResponse from(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getInstructorId(),
                course.getTitle(),
                course.getDescription(),
                course.getPrice(),
                course.getEnrolledCount(),
                course.isPublished(),
                course.getCreatedAt(),
                course.getUpdatedAt()
        );
    }
}
