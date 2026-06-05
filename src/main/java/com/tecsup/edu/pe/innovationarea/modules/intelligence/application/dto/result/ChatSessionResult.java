package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ChatSessionResult(
        UUID id,
        UUID userId,
        String title,
        String status,
        Instant createdAt,
        Instant updatedAt
) {
}
