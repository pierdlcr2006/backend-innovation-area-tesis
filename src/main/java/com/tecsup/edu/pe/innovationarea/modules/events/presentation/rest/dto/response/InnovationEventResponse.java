package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record InnovationEventResponse(
        UUID id,
        @Schema(description = "Tipo de evento institucional.", allowableValues = {"PITCH_COMPETITION", "INNOVATION_CHALLENGE"})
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
