package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import java.util.UUID;

public record ProjectTimelineActorResponse(
        UUID id,
        String fullName,
        String institutionalEmail,
        String userType,
        String campusCode,
        String photoUrl
) {
}
