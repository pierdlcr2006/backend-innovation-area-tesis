package com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ProjectKnowledgeChunk(
        UUID id,
        UUID projectId,
        String projectName,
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
        UUID projectOwnerId,
        String projectStatus,
        String campusCode,
        String innovationLineCode,
        String contentHash,
        int chunkIndex,
        Integer pageNumber,
        String embeddingModel,
        boolean active,
        Instant indexedAt
) {
    public static ProjectKnowledgeChunk fromSource(ProjectKnowledgeSource source, String content, List<Double> embedding, String contentHash, int chunkIndex, String embeddingModel, Instant indexedAt) {
        return new ProjectKnowledgeChunk(
                UUID.randomUUID(),
                source.projectId(),
                source.projectName(),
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
                source.projectOwnerId(),
                source.projectStatus(),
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
