package com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ApplicationKnowledgeChunk(
        UUID id,
        UUID applicationId,
        String applicationTitle,
        KnowledgeSourceType sourceType,
        UUID sourceId,
        String sourceName,
        String content,
        List<Double> embedding,
        Map<String, Object> metadata,
        UUID submittedBy,
        String submittedByName,
        Instant submittedAt,
        UUID uploadedBy,
        String uploadedByName,
        Instant uploadedAt,
        UUID applicantUserId,
        String applicationStatus,
        String campusCode,
        String innovationLineCode,
        String contentHash,
        int chunkIndex,
        Integer pageNumber,
        String embeddingModel,
        boolean active,
        Instant indexedAt
) {
    public static ApplicationKnowledgeChunk fromSource(ApplicationKnowledgeSource source, String content, List<Double> embedding, String contentHash, int chunkIndex, String embeddingModel, Instant indexedAt) {
        return new ApplicationKnowledgeChunk(
                UUID.randomUUID(),
                source.applicationId(),
                source.applicationTitle(),
                source.sourceType(),
                source.sourceId(),
                source.sourceName(),
                content,
                embedding,
                source.metadata(),
                source.submittedBy(),
                source.submittedByName(),
                source.submittedAt(),
                source.uploadedBy(),
                source.uploadedByName(),
                source.uploadedAt(),
                source.applicantUserId(),
                source.applicationStatus(),
                source.campusCode(),
                source.innovationLineCode(),
                contentHash,
                chunkIndex,
                source.pageNumber(),
                embeddingModel,
                true,
                indexedAt
        );
    }
}
