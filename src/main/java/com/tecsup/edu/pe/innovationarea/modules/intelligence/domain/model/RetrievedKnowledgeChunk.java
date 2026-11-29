package com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record RetrievedKnowledgeChunk(
        UUID id,
        UUID applicationId,
        String applicationTitle,
        KnowledgeSourceType sourceType,
        UUID sourceId,
        String sourceName,
        String content,
        Map<String, Object> metadata,
        UUID submittedBy,
        String submittedByName,
        Instant submittedAt,
        Integer pageNumber,
        int chunkIndex,
        double score
) {
}
