package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ChallengeResponse(
        UUID id,
        UUID editionId,
        String title,
        String description,
        String problemStatement,
        String expectedOutcome,
        String sponsor,
        String innovationLineCode,
        String status,
        UUID createdBy,
        UUID updatedBy,
        Instant createdAt,
        Instant updatedAt
) {
}
