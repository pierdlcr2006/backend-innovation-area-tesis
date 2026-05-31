package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.util.UUID;

public record ProjectTimelineActorResult(
        UUID id,
        String fullName,
        String institutionalEmail,
        String userType,
        String campusCode,
        String photoUrl
) {
}
