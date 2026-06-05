package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ChatMessageResponse(
        UUID id,
        UUID sessionId,
        String role,
        String content,
        Instant createdAt
) {
}
