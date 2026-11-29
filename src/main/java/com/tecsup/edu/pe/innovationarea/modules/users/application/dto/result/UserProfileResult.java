package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result;

import java.time.Instant;
import java.util.Set;

public record UserProfileResult(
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
        Set<RoleSummaryResult> roles,
        Set<String> permissions,
        Instant createdAt,
        Instant updatedAt,
        Instant lastLoginAt
) {
}
