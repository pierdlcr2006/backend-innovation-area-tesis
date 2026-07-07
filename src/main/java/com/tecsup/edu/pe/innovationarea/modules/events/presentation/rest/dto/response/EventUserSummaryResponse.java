package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response;

import java.util.UUID;

public record EventUserSummaryResponse(
        UUID id,
        String fullName,
        String institutionalEmail,
        String userType,
        String campusCode,
        String photoUrl
) {
}
