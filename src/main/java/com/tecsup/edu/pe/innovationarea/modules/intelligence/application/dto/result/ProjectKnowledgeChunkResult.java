package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ProjectKnowledgeChunkResult(
        UUID id,
        UUID projectId,
        String projectName,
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
