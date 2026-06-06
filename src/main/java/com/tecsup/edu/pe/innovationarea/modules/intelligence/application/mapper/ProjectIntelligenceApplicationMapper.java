package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.mapper;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatMessageResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSessionResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSourceResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ProjectKnowledgeChunkResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatMessage;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatSession;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ProjectKnowledgeChunk;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.RetrievedKnowledgeChunk;

import java.time.Instant;

public final class ProjectIntelligenceApplicationMapper {

    private ProjectIntelligenceApplicationMapper() {
    }

    public static ChatSessionResult toResult(ChatSession session) {
        return new ChatSessionResult(session.id(), session.userId(), session.projectId(), session.title(), session.status().name(), session.createdAt(), session.updatedAt());
    }

    public static ChatMessageResult toResult(ChatMessage message) {
        return new ChatMessageResult(message.id(), message.sessionId(), message.role().name(), message.content(), message.createdAt());
    }

    public static ChatSourceResult toSourceResult(RetrievedKnowledgeChunk chunk) {
        return toSourceResult(chunk, null, null);
    }

    public static ChatSourceResult toSourceResult(RetrievedKnowledgeChunk chunk, String signedFileUrl, Instant signedFileUrlExpiresAt) {
        return new ChatSourceResult(
                chunk.id(),
                chunk.projectId(),
                chunk.projectName(),
                chunk.sourceType().name(),
                chunk.sourceId(),
                chunk.sourceName(),
                chunk.submittedBy(),
                chunk.submittedByName(),
                chunk.submittedAt(),
                chunk.pageNumber(),
                metadataText(chunk.metadata(), "fileUrl"),
                signedFileUrl,
                signedFileUrlExpiresAt,
                citationLabel(chunk.sourceName(), chunk.pageNumber()),
                chunk.chunkIndex(),
                chunk.score(),
                snippet(chunk.content(), 320)
        );
    }

    public static ProjectKnowledgeChunkResult toResult(ProjectKnowledgeChunk chunk) {
        return new ProjectKnowledgeChunkResult(
                chunk.id(),
                chunk.projectId(),
                chunk.projectName(),
                chunk.sourceType().name(),
                chunk.sourceId(),
                chunk.sourceName(),
                chunk.submittedBy(),
                chunk.submittedByName(),
                chunk.submittedAt(),
                chunk.chunkIndex(),
                chunk.pageNumber(),
                chunk.embeddingModel(),
                chunk.indexedAt(),
                snippet(chunk.content(), 320)
        );
    }

    private static String snippet(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        String normalized = value.replaceAll("\\s+", " ").trim();
        return normalized.length() <= maxLength ? normalized : normalized.substring(0, maxLength) + "...";
    }

    private static String metadataText(java.util.Map<String, Object> metadata, String key) {
        if (metadata == null || metadata.isEmpty()) {
            return null;
        }
        Object value = metadata.get(key);
        return value == null ? null : value.toString();
    }

    private static String citationLabel(String sourceName, Integer pageNumber) {
        String name = sourceName == null || sourceName.isBlank() ? "Source" : sourceName;
        return pageNumber == null ? name : name + " - page " + pageNumber;
    }
}
