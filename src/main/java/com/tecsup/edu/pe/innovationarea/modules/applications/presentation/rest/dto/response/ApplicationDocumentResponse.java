package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ApplicationDocumentResponse(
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
