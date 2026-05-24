package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record ProjectSummaryResponse(
        UUID id,
        String name,
        String executiveSummary,
        UUID innovationLineId,
        String status,
        String visibility,
        String campusCode,
        String careerCode,
        int version,
        Set<String> tags,
        UUID createdBy,
        Instant createdAt,
        Instant updatedAt
) {
}
