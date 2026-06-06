package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ApplicationDocumentResult(
        UUID id,
        String fileName,
        String fileUrl,
        String contentType,
        long fileSize,
        String documentType,
        UUID uploadedBy,
        Instant uploadedAt
) {
}
