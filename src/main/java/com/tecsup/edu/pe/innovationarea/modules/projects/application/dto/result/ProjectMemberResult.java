package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ProjectMemberResult(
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
