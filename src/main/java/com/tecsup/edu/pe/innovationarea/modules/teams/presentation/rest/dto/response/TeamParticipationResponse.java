package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record TeamParticipationResponse(
        UUID id,
        UUID actorId,
        UUID targetUserId,
        String type,
        String description,
        Instant occurredAt
) {
}
