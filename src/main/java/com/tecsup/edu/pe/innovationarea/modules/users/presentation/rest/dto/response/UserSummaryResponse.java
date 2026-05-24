package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response;

import java.util.Set;

public record UserSummaryResponse(
        String id,
        String fullName,
        String institutionalEmail,
        String campusCode,
        String userType,
        String status,
        Set<String> roles
) {
}
