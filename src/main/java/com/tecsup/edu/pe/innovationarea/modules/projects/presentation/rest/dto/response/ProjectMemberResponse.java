package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ProjectMemberResponse(
        UUID id,
        UUID userId,
        String role,
        boolean active,
        Instant joinedAt,
        Instant removedAt,
        String fullName,
        String photoUrl
) {
}
