package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ApplicationKnowledgeChunkResult(
        UUID id,
        UUID applicationId,
        String applicationTitle,
        String sourceType,
        UUID sourceId,
        String sourceName,
        UUID submittedBy,
        String submittedByName,
        Instant submittedAt,
        int chunkIndex,
        Integer pageNumber,
        String embeddingModel,
        Instant indexedAt,
        String snippet
) {
}
