package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command;

import java.io.InputStream;
import java.util.UUID;

public record UploadApplicationDocumentCommand(
        UUID applicationId,
        String fileName,
        String contentType,
        long size,
        InputStream content,
        String documentType,
        UUID actorId
) {
}
