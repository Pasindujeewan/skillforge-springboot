package com.skillforge.enrollmentservice.service;

import com.skillforge.contracts.messaging.StudentEnrolledEvent;
import com.skillforge.enrollmentservice.client.CourseServiceClient;
import com.skillforge.enrollmentservice.dto.EnrollmentResponse;
import com.skillforge.enrollmentservice.dto.EnrollmentStatusResponse;
import com.skillforge.enrollmentservice.entity.Enrollment;
import com.skillforge.enrollmentservice.entity.EnrollmentStatus;
import com.skillforge.enrollmentservice.repository.EnrollmentRepository;
import com.skillforge.enrollmentservice.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseServiceClient courseServiceClient;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Transactional
    public EnrollmentResponse enroll(
            UUID courseId,
            AuthenticatedUser student,
            JwtAuthenticationToken authentication
    ) {
        var existing = enrollmentRepository.findForUpdateByStudentIdAndCourseId(
                student.userId(),
                courseId
        );
        if (existing.isPresent()
                && existing.get().getStatus() == EnrollmentStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student is already enrolled in this course"
            );
        }

        courseServiceClient.requirePublishedCourse(courseId, authentication);

        if (existing.isPresent()) {
            Enrollment enrollment = existing.get();
            enrollment.reactivate();
            Enrollment saved = enrollmentRepository.save(enrollment);
            publishEnrollmentEvent(saved);
            return EnrollmentResponse.from(saved);
        }

        try {
            Enrollment enrollment = new Enrollment(student.userId(), courseId);
            Enrollment saved = enrollmentRepository.saveAndFlush(enrollment);
            publishEnrollmentEvent(saved);
            return EnrollmentResponse.from(saved);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student is already enrolled in this course",
                    exception
            );
        }
    }

    @Transactional
    public EnrollmentResponse cancel(UUID enrollmentId, AuthenticatedUser student) {
        Enrollment enrollment = getOwnedEnrollment(enrollmentId, student);
        enrollment.cancel();
        return EnrollmentResponse.from(enrollmentRepository.save(enrollment));
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getMyEnrollments(AuthenticatedUser student) {
        return enrollmentRepository.findByStudentIdOrderByCreatedAtDesc(student.userId())
                .stream()
                .map(EnrollmentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public EnrollmentResponse getEnrollment(
            UUID enrollmentId,
            AuthenticatedUser student
    ) {
        return EnrollmentResponse.from(getOwnedEnrollment(enrollmentId, student));
    }

    @Transactional(readOnly = true)
    public EnrollmentStatusResponse checkEnrollment(
            UUID courseId,
            AuthenticatedUser student
    ) {
        return enrollmentRepository.findByStudentIdAndCourseId(
                        student.userId(),
                        courseId
                )
                .map(enrollment -> new EnrollmentStatusResponse(
                        courseId,
                        enrollment.getStatus() == EnrollmentStatus.ACTIVE,
                        enrollment.getStatus()
                ))
                .orElseGet(() -> new EnrollmentStatusResponse(
                        courseId,
                        false,
                        null
                ));
    }

    private Enrollment getOwnedEnrollment(
            UUID enrollmentId,
            AuthenticatedUser student
    ) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Enrollment not found"
                ));
        if (!enrollment.getStudentId().equals(student.userId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Enrollment not found"
            );
        }
        return enrollment;
    }

    private void publishEnrollmentEvent(Enrollment enrollment) {
        applicationEventPublisher.publishEvent(new StudentEnrolledEvent(
                UUID.randomUUID(),
                enrollment.getId(),
                enrollment.getStudentId(),
                enrollment.getCourseId(),
                Instant.now()
        ));
    }
}
