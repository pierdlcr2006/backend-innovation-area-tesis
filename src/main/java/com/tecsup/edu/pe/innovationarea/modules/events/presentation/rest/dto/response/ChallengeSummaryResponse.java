package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record ChallengeSummaryResponse(
        UUID id,
        UUID editionId,
        String title,
        String description,
        String problemStatement,
        String expectedOutcome,
        String sponsor,
        String innovationLineCode,
        @Schema(description = "Estado del ciclo de vida del reto.", allowableValues = {"DRAFT", "OPEN", "CLOSED", "ARCHIVED"})
        String status,
        EventEditionSummaryResponse edition,
        UUID createdBy,
        EventUserSummaryResponse createdByUser,
        UUID updatedBy,
        EventUserSummaryResponse updatedByUser,
        Instant createdAt,
        Instant updatedAt
) {
}
