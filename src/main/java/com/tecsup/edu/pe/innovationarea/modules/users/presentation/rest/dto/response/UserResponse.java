package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response;

import java.time.Instant;
import java.util.Set;

public record UserResponse(
        String id,
        String firstName,
        String lastName,
        String fullName,
        String institutionalEmail,
        String personalEmail,
        String dni,
        String phone,
        String photoUrl,
        String campusCode,
        String careerCode,
        String areaCode,
        String userType,
        String status,
        String provider,
        Set<RoleSummaryResponse> roles,
        Set<String> permissions,
        Instant createdAt,
        Instant updatedAt,
        Instant lastLoginAt
) {
}
