package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ChatSourceResult(
        UUID chunkId,
        UUID applicationId,
        String applicationTitle,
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
