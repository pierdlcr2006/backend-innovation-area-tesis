package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ProjectStageResponse(
        UUID id,
        String name,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        boolean completed,
        int orderIndex,
        UUID createdBy,
        Instant createdAt,
        Instant completedAt
) {
}
