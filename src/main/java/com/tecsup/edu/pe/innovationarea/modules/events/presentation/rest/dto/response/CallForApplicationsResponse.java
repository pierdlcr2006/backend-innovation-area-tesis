package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record CallForApplicationsResponse(
        UUID id,
        UUID editionId,
        String title,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        @Schema(description = "Estado del ciclo de vida de la convocatoria. Enum CallStatus: DRAFT, OPEN, CLOSED, ARCHIVED. Solo una convocatoria puede estar OPEN por edicion.", allowableValues = {"DRAFT", "OPEN", "CLOSED", "ARCHIVED"})
        String status,
        String rules,
        String requirements,
        Integer maxTeamSize,
        UUID createdBy,
        UUID updatedBy,
        Instant createdAt,
        Instant updatedAt
) {
}
