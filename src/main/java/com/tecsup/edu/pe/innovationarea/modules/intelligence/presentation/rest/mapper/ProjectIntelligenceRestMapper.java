package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.mapper;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.ReindexProjectKnowledgeCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.StartChatSessionCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.StreamProjectChatCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatMessageResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSessionResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSourceResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ProjectKnowledgeChunkResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ProjectKnowledgeReindexResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.request.StartProjectChatSessionRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.request.StreamProjectChatRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ChatMessageResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ChatSessionResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ChatSourceResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ProjectKnowledgeChunkResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ProjectKnowledgeReindexResponse;

import java.util.UUID;

public final class ProjectIntelligenceRestMapper {

    private ProjectIntelligenceRestMapper() {
    }

    public static StartChatSessionCommand toCommand(StartProjectChatSessionRequest request, UUID actorId) {
        return toCommand(request, actorId, null);
    }

    public static StartChatSessionCommand toCommand(StartProjectChatSessionRequest request, UUID actorId, UUID projectId) {
        return new StartChatSessionCommand(actorId, projectId, request == null ? null : request.title());
    }

    public static StreamProjectChatCommand toCommand(UUID sessionId, StreamProjectChatRequest request, UUID actorId) {
        return new StreamProjectChatCommand(sessionId, actorId, request.question(), request.projectId(), request.campusCode());
    }

    public static ReindexProjectKnowledgeCommand toReindexCommand(UUID projectId, UUID actorId) {
        return new ReindexProjectKnowledgeCommand(projectId, actorId);
    }

    public static ChatSessionResponse toResponse(ChatSessionResult result) {
        return new ChatSessionResponse(result.id(), result.userId(), result.projectId(), result.title(), result.status(), result.createdAt(), result.updatedAt());
    }

    public static ChatMessageResponse toResponse(ChatMessageResult result) {
        return new ChatMessageResponse(result.id(), result.sessionId(), result.role(), result.content(), result.createdAt());
    }

    public static ChatSourceResponse toResponse(ChatSourceResult result) {
        return new ChatSourceResponse(result.chunkId(), result.projectId(), result.projectName(), result.sourceType(), result.sourceId(), result.sourceName(), result.submittedBy(), result.submittedByName(), result.submittedAt(), result.pageNumber(), result.fileUrl(), result.signedFileUrl(), result.signedFileUrlExpiresAt(), result.citationLabel(), result.chunkIndex(), result.score(), result.snippet());
    }

    public static ProjectKnowledgeChunkResponse toResponse(ProjectKnowledgeChunkResult result) {
        return new ProjectKnowledgeChunkResponse(result.id(), result.projectId(), result.projectName(), result.sourceType(), result.sourceId(), result.sourceName(), result.submittedBy(), result.submittedByName(), result.submittedAt(), result.chunkIndex(), result.pageNumber(), result.embeddingModel(), result.indexedAt(), result.snippet());
    }

    public static ProjectKnowledgeReindexResponse toResponse(ProjectKnowledgeReindexResult result) {
        return new ProjectKnowledgeReindexResponse(result.projectId(), result.sourcesIndexed(), result.chunksIndexed(), result.embeddingModel(), result.indexedAt());
    }
}
