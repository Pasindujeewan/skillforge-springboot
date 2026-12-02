package com.skillforge.courseservice.controller;

import com.skillforge.courseservice.dto.CourseCreateRequest;
import com.skillforge.courseservice.dto.CourseResponse;
import com.skillforge.courseservice.dto.CourseUpdateRequest;
import com.skillforge.courseservice.security.CurrentUserService;
import com.skillforge.courseservice.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final CurrentUserService currentUserService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse createCourse(
            JwtAuthenticationToken authentication,
            @Valid @RequestBody CourseCreateRequest request
    ) {
        return courseService.createCourse(
                request,
                currentUserService.getCurrentUser(authentication)
        );
    }

    @GetMapping
    public List<CourseResponse> getPublishedCourses() {
        return courseService.getPublishedCourses();
    }

    @GetMapping("/mine")
    public List<CourseResponse> getInstructorCourses(
            JwtAuthenticationToken authentication
    ) {
        return courseService.getInstructorCourses(
                currentUserService.getCurrentUser(authentication)
        );
    }

    @GetMapping("/{id}")
    public CourseResponse getCourse(
            @PathVariable UUID id,
            @org.springframework.security.core.annotation.AuthenticationPrincipal JwtAuthenticationToken authentication
    ) {
        return courseService.getCourse(
                id,
                currentUserService.getCurrentUser(authentication)
        );
    }

    @PutMapping("/{id}")
    public CourseResponse updateCourse(
            @PathVariable UUID id,
            JwtAuthenticationToken authentication,
            @Valid @RequestBody CourseUpdateRequest request
    ) {
        return courseService.updateCourse(
                id,
                request,
                currentUserService.getCurrentUser(authentication)
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCourse(
            @PathVariable UUID id,
            JwtAuthenticationToken authentication
    ) {
        courseService.deleteCourse(
                id,
                currentUserService.getCurrentUser(authentication)
        );
    }

    @PostMapping("/{id}/publish")
    public CourseResponse publishCourse(
            @PathVariable UUID id,
            JwtAuthenticationToken authentication
    ) {
        return courseService.publishCourse(
                id,
                currentUserService.getCurrentUser(authentication)
        );
    }
}
