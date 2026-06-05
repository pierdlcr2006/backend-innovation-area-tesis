package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ProjectKnowledgeChunkResponse(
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
