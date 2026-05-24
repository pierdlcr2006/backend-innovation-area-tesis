package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ProjectDocumentResponse(
        UUID id,
        String fileName,
        String fileUrl,
        String contentType,
        long size,
        String documentType,
        UUID uploadedBy,
        Instant uploadedAt
) {
}
