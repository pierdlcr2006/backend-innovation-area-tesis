package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ProjectCommentResult(
        UUID id,
        UUID authorId,
        String content,
        String kind,
        Instant createdAt,
        Instant editedAt
) {
    public ProjectCommentResult(UUID id, UUID authorId, String content, String kind, Instant createdAt) {
        this(id, authorId, content, kind, createdAt, null);
    }
}
