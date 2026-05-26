package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record ProjectSummaryResult(
        UUID id,
        String name,
        String executiveSummary,
        UUID innovationLineId,
        String status,
        String visibility,
        String campusCode,
        String careerCode,
        LocalDate startDate,
        LocalDate endDate,
        int version,
        Set<String> tags,
        UUID createdBy,
        Instant createdAt,
        Instant updatedAt
) {
}
