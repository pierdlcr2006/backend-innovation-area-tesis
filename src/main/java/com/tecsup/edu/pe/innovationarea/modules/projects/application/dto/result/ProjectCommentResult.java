package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ProjectCommentResult(
        UUID id,
        UUID authorId,
        String content,
        String kind,
        Instant createdAt
) {
}
