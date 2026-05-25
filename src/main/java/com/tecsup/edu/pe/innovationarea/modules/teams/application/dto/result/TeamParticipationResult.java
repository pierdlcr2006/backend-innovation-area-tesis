package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record TeamParticipationResult(
        UUID id,
        UUID actorId,
        String type,
        String description,
        Instant occurredAt
) {
}
