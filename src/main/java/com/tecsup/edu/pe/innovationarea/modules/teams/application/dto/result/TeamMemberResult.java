package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record TeamMemberResult(
        UUID id,
        UUID userId,
        String role,
        boolean active,
        Instant joinedAt,
        Instant removedAt
) {
}
