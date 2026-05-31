package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record ProjectTeamCandidateResponse(
        UUID id,
        String name,
        String description,
        String campusCode,
        String status,
        long memberCount,
        Set<String> tags,
        Instant createdAt,
        Instant updatedAt
) {
}
