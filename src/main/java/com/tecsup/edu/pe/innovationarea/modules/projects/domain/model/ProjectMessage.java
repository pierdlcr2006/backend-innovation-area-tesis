package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProjectMessage(UUID id, UUID projectId, UUID authorId, String authorName, String body,
                             Instant createdAt, List<ProjectMessageAttachment> attachments) {
    public ProjectMessage {
        if (id == null || projectId == null || authorId == null || createdAt == null) {
            throw new IllegalArgumentException("Identificadores y fecha del mensaje obligatorios");
        }
        body = body == null ? "" : body.trim();
        if (body.isEmpty() || body.length() > 4000) {
            throw new BusinessException("PROJECT_MESSAGE_BODY_INVALID", "El mensaje debe tener entre 1 y 4000 caracteres");
        }
        attachments = List.copyOf(attachments);
    }
}
