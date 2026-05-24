package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result;

import java.util.Set;

public record UserSummaryResult(
        String id,
        String fullName,
        String institutionalEmail,
        String campusCode,
        String userType,
        String status,
        Set<String> roles
) {
}
