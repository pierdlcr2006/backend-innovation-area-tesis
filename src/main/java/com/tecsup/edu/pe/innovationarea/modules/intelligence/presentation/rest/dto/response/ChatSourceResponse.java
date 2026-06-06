package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ChatSourceResponse(
        UUID chunkId,
        UUID projectId,
        String projectName,
        String sourceType,
        UUID sourceId,
        String sourceName,
        UUID submittedBy,
        String submittedByName,
        Instant submittedAt,
        Integer pageNumber,
        String fileUrl,
        String signedFileUrl,
        Instant signedFileUrlExpiresAt,
        String citationLabel,
        int chunkIndex,
        double score,
        String snippet
) {
}
