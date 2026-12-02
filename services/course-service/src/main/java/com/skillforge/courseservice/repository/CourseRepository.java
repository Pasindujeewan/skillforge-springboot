package com.skillforge.courseservice.repository;

import com.skillforge.courseservice.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {
    List<Course> findByPublishedTrueOrderByCreatedAtDesc();
    List<Course> findByInstructorIdOrderByCreatedAtDesc(Long instructorId);
}
