package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record TeamProjectResult(
        UUID id,
        UUID projectId,
        UUID linkedBy,
        Instant linkedAt,
        boolean active,
        Instant unlinkedAt
) {
}
