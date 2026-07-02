package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record EventEditionSummaryResponse(
        UUID id,
        String name,
        int year,
        @Schema(description = "Periodo institucional de la edicion.", allowableValues = {"MID_YEAR", "END_YEAR"})
        String period,
        LocalDate startDate,
        LocalDate endDate,
        @Schema(description = "Estado del ciclo de vida de la edicion.", allowableValues = {"DRAFT", "OPEN", "CLOSED", "ARCHIVED"})
        String status,
        EventEditionEventResponse event,
        UUID createdBy,
        UUID updatedBy,
        Instant createdAt,
        Instant updatedAt
) {
}
