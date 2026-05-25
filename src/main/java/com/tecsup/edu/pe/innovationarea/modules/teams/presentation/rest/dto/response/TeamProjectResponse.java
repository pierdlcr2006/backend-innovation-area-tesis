package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record TeamProjectResponse(
        UUID id,
        UUID projectId,
        UUID linkedBy,
        Instant linkedAt,
        boolean active,
        Instant unlinkedAt
) {
}
