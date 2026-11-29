package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record TeamMemberDetailsResult(
        UUID id,
        UUID userId,
        TeamMemberUserResult user,
        String role,
        boolean active,
        Instant joinedAt,
        Instant removedAt
) {
}
