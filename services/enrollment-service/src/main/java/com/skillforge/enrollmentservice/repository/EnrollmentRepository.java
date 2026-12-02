package com.skillforge.enrollmentservice.repository;

import com.skillforge.enrollmentservice.entity.Enrollment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {
    List<Enrollment> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    Optional<Enrollment> findByStudentIdAndCourseId(
            Long studentId,
            UUID courseId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT enrollment FROM Enrollment enrollment "
            + "WHERE enrollment.studentId = :studentId AND enrollment.courseId = :courseId")
    Optional<Enrollment> findForUpdateByStudentIdAndCourseId(
            @Param("studentId") Long studentId,
            @Param("courseId") UUID courseId
    );
}
