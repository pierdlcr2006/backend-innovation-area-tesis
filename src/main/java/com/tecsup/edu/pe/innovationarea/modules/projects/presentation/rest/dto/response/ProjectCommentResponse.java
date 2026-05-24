package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ProjectCommentResponse(
        UUID id,
        UUID authorId,
        String content,
        Instant createdAt
) {
}
