package com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record ProjectKnowledgeSource(
        UUID projectId,
        String projectName,
        KnowledgeSourceType sourceType,
        UUID sourceId,
        String sourceName,
        String content,
        Map<String, Object> metadata,
        UUID submittedBy,
        String submittedByName,
        Instant submittedAt,
        UUID uploadedBy,
        String uploadedByName,
        Instant uploadedAt,
        UUID projectOwnerId,
        String projectStatus,
        String campusCode,
        String innovationLineCode,
        Integer pageNumber
) {
}
