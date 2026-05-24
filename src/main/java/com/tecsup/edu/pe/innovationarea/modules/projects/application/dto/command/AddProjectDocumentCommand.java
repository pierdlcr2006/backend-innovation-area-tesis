package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.util.UUID;

public record AddProjectDocumentCommand(
        UUID projectId,
        String fileName,
        String fileUrl,
        String contentType,
        long size,
        String documentType,
        UUID actorId
) {
}
