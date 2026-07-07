package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result;

import java.util.UUID;

public record EventUserSummaryResult(
        UUID id,
        String fullName,
        String institutionalEmail,
        String userType,
        String campusCode,
        String photoUrl
) {
}
