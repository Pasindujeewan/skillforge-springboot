package com.skillforge.enrollmentservice.repository;

import com.skillforge.enrollmentservice.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {
    List<Enrollment> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, UUID courseId);
}
