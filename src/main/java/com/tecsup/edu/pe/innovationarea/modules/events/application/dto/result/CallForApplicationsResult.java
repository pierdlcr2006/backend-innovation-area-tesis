package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record CallForApplicationsResult(
        UUID id,
        UUID editionId,
        String title,
        String description,
        LocalDate startDate,
        LocalDate endDate,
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
