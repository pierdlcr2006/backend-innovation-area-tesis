package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ApplicationKnowledgeReindexResult(
        UUID applicationId,
        int sourcesIndexed,
        int chunksIndexed,
        String embeddingModel,
        Instant indexedAt
) {
}
