package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ChatSourceResult(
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
        int chunkIndex,
        double score,
        String snippet
) {
}
