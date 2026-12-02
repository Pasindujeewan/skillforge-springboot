package com.skillforge.enrollmentservice.security;

public record AuthenticatedUser(
        Long userId,
        String email,
        String role
) {
}
