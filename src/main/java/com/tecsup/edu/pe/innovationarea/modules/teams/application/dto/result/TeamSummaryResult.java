package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record TeamSummaryResult(
        UUID id,
        String name,
        String description,
        String campusCode,
        String status,
        int version,
        Set<String> tags,
        UUID createdBy,
        Instant createdAt,
        Instant updatedAt
) {
}
