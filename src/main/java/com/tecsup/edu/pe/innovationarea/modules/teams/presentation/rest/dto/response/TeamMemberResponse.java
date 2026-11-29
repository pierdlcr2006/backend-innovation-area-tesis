package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record TeamMemberResponse(
        UUID id,
        TeamMemberUserResponse user,
        String role,
        boolean active,
        Instant joinedAt,
        Instant removedAt
) {
}
