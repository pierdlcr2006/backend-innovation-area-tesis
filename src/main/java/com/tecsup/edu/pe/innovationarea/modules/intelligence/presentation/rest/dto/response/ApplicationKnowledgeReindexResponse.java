package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ApplicationKnowledgeReindexResponse(
        UUID applicationId,
        int sourcesIndexed,
        int chunksIndexed,
        String embeddingModel,
        Instant indexedAt
) {
}
