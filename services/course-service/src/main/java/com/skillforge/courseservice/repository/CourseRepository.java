package com.skillforge.courseservice.repository;

import com.skillforge.courseservice.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {
    List<Course> findByPublishedTrueOrderByCreatedAtDesc();
    List<Course> findByInstructorIdOrderByCreatedAtDesc(Long instructorId);

    @Modifying
    @Query("UPDATE Course course SET course.enrolledCount = course.enrolledCount + 1, "
            + "course.updatedAt = CURRENT_TIMESTAMP "
            + "WHERE course.id = :courseId")
    int incrementEnrolledCount(@Param("courseId") UUID courseId);
}
