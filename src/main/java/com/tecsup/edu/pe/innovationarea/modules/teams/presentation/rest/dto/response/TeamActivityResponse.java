package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record TeamActivityResponse(
        UUID id,
        TeamActivityActorResponse actor,
        UUID targetUserId,
        String type,
        String description,
        Instant occurredAt
) {
}
