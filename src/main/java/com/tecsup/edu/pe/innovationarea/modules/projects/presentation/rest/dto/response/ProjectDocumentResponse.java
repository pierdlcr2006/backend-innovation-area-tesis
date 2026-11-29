package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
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
        Instant uploadedAt,
        @Schema(description = "Feedback del mentor al que está adjunto; null si es un documento independiente.") UUID feedbackId
) {
}
