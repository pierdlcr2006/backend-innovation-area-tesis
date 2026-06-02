package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record InnovationEventResult(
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
