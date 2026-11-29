package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.Instant;
import java.util.UUID;
import java.util.List;

public record ProjectCommentResult(
        UUID id,
        UUID authorId,
        String content,
        String kind,
        Instant createdAt,
        Instant editedAt,
        UUID stageId,
        List<ProjectDocumentResult> attachments
) {
    public ProjectCommentResult {
        attachments = attachments == null ? List.of() : List.copyOf(attachments);
    }

    public ProjectCommentResult(UUID id, UUID authorId, String content, String kind, Instant createdAt) {
        this(id, authorId, content, kind, createdAt, null, null, List.of());
    }

    public ProjectCommentResult(UUID id, UUID authorId, String content, String kind, Instant createdAt, Instant editedAt) {
        this(id, authorId, content, kind, createdAt, editedAt, null, List.of());
    }
}
