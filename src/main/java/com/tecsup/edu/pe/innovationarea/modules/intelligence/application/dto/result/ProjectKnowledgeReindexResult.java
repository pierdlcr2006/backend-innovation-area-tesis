package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ProjectKnowledgeReindexResult(
        UUID projectId,
        int sourcesIndexed,
        int chunksIndexed,
        String embeddingModel,
        Instant indexedAt
) {
}
