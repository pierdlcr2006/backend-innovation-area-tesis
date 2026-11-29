package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.time.Instant;
import java.util.UUID;

public record ApplicationChatDocumentContext(
        UUID documentId,
        String fileName,
        String documentType,
        String contentType,
        long fileSize,
        String fileUrl,
        UUID uploadedBy,
        String uploadedByName,
        Instant uploadedAt
) {
}
