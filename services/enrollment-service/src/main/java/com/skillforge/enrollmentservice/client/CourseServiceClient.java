package com.skillforge.enrollmentservice.client;

import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Component
public class CourseServiceClient {

    private final RestClient restClient;

    public CourseServiceClient(
            @Value("${course-service.base-url}") String baseUrl
    ) {
        this.restClient = RestClient.create(baseUrl);
    }

    public void requirePublishedCourse(
            UUID courseId,
            JwtAuthenticationToken authentication
    ) {
        CourseSummary course;
        try {
            course = restClient.get()
                    .uri("/api/courses/{id}", courseId)
                    .headers(headers ->
                            headers.setBearerAuth(
                                    authentication.getToken().getTokenValue()
                            )
                    )
                    .retrieve()
                    .body(CourseSummary.class);
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Published course not found",
                    exception
            );
        } catch (ResourceAccessException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Course service is unavailable",
                    exception
            );
        } catch (RestClientResponseException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Course service returned HTTP " + exception.getStatusCode().value(),
                    exception
            );
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Could not verify course availability",
                    exception
            );
        }

        if (course == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Course service returned an empty response"
            );
        }
        if (!course.published()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Published course not found"
            );
        }
    }
}
