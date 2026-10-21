package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ProjectDocumentResult(
        UUID id,
        String fileName,
        String fileUrl,
        String contentType,
        long size,
        String documentType,
        UUID uploadedBy,
        Instant uploadedAt,
        UUID feedbackId
) {
    public ProjectDocumentResult(UUID id, String fileName, String fileUrl, String contentType, long size,
                                 String documentType, UUID uploadedBy, Instant uploadedAt) {
        this(id, fileName, fileUrl, contentType, size, documentType, uploadedBy, uploadedAt, null);
    }
}
