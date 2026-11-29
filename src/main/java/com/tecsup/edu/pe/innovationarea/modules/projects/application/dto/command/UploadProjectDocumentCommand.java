package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.io.InputStream;
import java.util.UUID;

public record UploadProjectDocumentCommand(
        UUID projectId,
        String fileName,
        String contentType,
        long size,
        String documentType,
        InputStream content,
        UUID actorId
) {
}
