package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ChatSessionResponse(
        UUID id,
        UUID userId,
        UUID applicationId,
        String title,
        String status,
        Instant createdAt,
        Instant updatedAt
) {
}
