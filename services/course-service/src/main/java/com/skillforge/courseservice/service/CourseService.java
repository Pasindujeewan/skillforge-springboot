package com.skillforge.courseservice.service;

import com.skillforge.contracts.messaging.StudentEnrolledEvent;
import com.skillforge.courseservice.dto.CourseCreateRequest;
import com.skillforge.courseservice.dto.CourseResponse;
import com.skillforge.courseservice.dto.CourseUpdateRequest;
import com.skillforge.courseservice.entity.Course;
import com.skillforge.courseservice.repository.CourseRepository;
import com.skillforge.courseservice.repository.ProcessedEnrollmentEventRepository;
import com.skillforge.courseservice.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final ProcessedEnrollmentEventRepository processedEnrollmentEventRepository;

    @Transactional
    public CourseResponse createCourse(
            CourseCreateRequest request,
            AuthenticatedUser instructor
    ) {
        Course course = new Course(
                instructor.userId(),
                request.title().trim(),
                request.description().trim(),
                request.price()
        );

        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> getPublishedCourses() {
        return courseRepository.findByPublishedTrueOrderByCreatedAtDesc()
                .stream()
                .map(CourseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> getInstructorCourses(AuthenticatedUser instructor) {
        requireInstructor(instructor);
        return courseRepository.findByInstructorIdOrderByCreatedAtDesc(instructor.userId())
                .stream()
                .map(CourseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse getCourse(UUID id, AuthenticatedUser viewer) {
        Course course = getCourseOrThrow(id);
        if (!course.isPublished()
                && (viewer == null || !course.getInstructorId().equals(viewer.userId()))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found");
        }
        return CourseResponse.from(course);
    }

    @Transactional
    public CourseResponse updateCourse(
            UUID id,
            CourseUpdateRequest request,
            AuthenticatedUser instructor
    ) {
        requireInstructor(instructor);
        Course course = getCourseOrThrow(id);
        requireOwnership(course, instructor);
        course.update(
                request.title().trim(),
                request.description().trim(),
                request.price()
        );
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public void deleteCourse(UUID id, AuthenticatedUser instructor) {
        requireInstructor(instructor);
        Course course = getCourseOrThrow(id);
        requireOwnership(course, instructor);
        courseRepository.delete(course);
    }

    @Transactional
    public CourseResponse publishCourse(UUID id, AuthenticatedUser instructor) {
        requireInstructor(instructor);
        Course course = getCourseOrThrow(id);
        requireOwnership(course, instructor);
        course.publish();
        return CourseResponse.from(courseRepository.save(course));
    }

    @Transactional
    public void recordEnrollment(StudentEnrolledEvent event) {
        int inserted = processedEnrollmentEventRepository.insertIfNotProcessed(
                event.eventId()
        );
        if (inserted == 0) {
            return;
        }

        int updated = courseRepository.incrementEnrolledCount(event.courseId());
        if (updated == 0) {
            throw new IllegalStateException(
                    "Cannot record enrollment for missing course " + event.courseId()
            );
        }
    }

    private Course getCourseOrThrow(UUID id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found"
                ));
    }

    private void requireInstructor(AuthenticatedUser user) {
        if (!"INSTRUCTOR".equalsIgnoreCase(user.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Instructor role required");
        }
    }

    private void requireOwnership(Course course, AuthenticatedUser instructor) {
        if (!course.getInstructorId().equals(instructor.userId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not own this course");
        }
    }
}
