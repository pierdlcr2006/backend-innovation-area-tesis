package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record InnovationEventResponse(
        UUID id,
        String type,
        String name,
        String description,
        boolean active,
        UUID createdBy,
        UUID updatedBy,
        Instant createdAt,
        Instant updatedAt
) {
}
