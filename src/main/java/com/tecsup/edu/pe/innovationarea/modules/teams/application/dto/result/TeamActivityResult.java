package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record TeamActivityResult(
        UUID id,
        TeamActivityActorResult actor,
        String type,
        String description,
        Instant occurredAt
) {
}
