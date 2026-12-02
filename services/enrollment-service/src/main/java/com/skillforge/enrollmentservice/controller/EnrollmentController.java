package com.skillforge.enrollmentservice.controller;

import com.skillforge.enrollmentservice.dto.EnrollmentCreateRequest;
import com.skillforge.enrollmentservice.dto.EnrollmentResponse;
import com.skillforge.enrollmentservice.dto.EnrollmentStatusResponse;
import com.skillforge.enrollmentservice.security.CurrentUserService;
import com.skillforge.enrollmentservice.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final CurrentUserService currentUserService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse enroll(
            JwtAuthenticationToken authentication,
            @Valid @RequestBody EnrollmentCreateRequest request
    ) {
        return enrollmentService.enroll(
                request.courseId(),
                currentUserService.getCurrentUser(authentication),
                authentication
        );
    }

    @DeleteMapping("/{id}")
    public EnrollmentResponse cancel(
            @PathVariable UUID id,
            JwtAuthenticationToken authentication
    ) {
        return enrollmentService.cancel(
                id,
                currentUserService.getCurrentUser(authentication)
        );
    }

    @GetMapping
    public List<EnrollmentResponse> getMyEnrollments(
            JwtAuthenticationToken authentication
    ) {
        return enrollmentService.getMyEnrollments(
                currentUserService.getCurrentUser(authentication)
        );
    }

    @GetMapping("/check")
    public EnrollmentStatusResponse checkEnrollment(
            @RequestParam UUID courseId,
            JwtAuthenticationToken authentication
    ) {
        return enrollmentService.checkEnrollment(
                courseId,
                currentUserService.getCurrentUser(authentication)
        );
    }

    @GetMapping("/{id}")
    public EnrollmentResponse getEnrollment(
            @PathVariable UUID id,
            JwtAuthenticationToken authentication
    ) {
        return enrollmentService.getEnrollment(
                id,
                currentUserService.getCurrentUser(authentication)
        );
    }
}
