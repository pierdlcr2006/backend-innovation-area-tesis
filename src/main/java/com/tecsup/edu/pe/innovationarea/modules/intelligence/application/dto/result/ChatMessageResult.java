package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ChatMessageResult(
        UUID id,
        UUID sessionId,
        String role,
        String content,
        Instant createdAt
) {
}
