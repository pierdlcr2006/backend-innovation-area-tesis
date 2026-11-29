package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.mapper;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.ReindexApplicationKnowledgeCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.StartChatSessionCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.StreamApplicationChatCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatMessageResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSessionResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSourceResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ApplicationKnowledgeChunkResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ApplicationKnowledgeReindexResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.request.StartApplicationChatSessionRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.request.StreamApplicationChatRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ChatMessageResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ChatSessionResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ChatSourceResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ApplicationKnowledgeChunkResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ApplicationKnowledgeReindexResponse;

import java.util.UUID;

public final class ApplicationIntelligenceRestMapper {

    private ApplicationIntelligenceRestMapper() {
    }

    public static StartChatSessionCommand toCommand(StartApplicationChatSessionRequest request, UUID actorId) {
        return toCommand(request, actorId, null);
    }

    public static StartChatSessionCommand toCommand(StartApplicationChatSessionRequest request, UUID actorId, UUID applicationId) {
        return new StartChatSessionCommand(actorId, applicationId, request == null ? null : request.title());
    }

    public static StreamApplicationChatCommand toCommand(UUID sessionId, StreamApplicationChatRequest request, UUID actorId) {
        return new StreamApplicationChatCommand(sessionId, actorId, request.question(), request.applicationId(), request.campusCode());
    }

    public static ReindexApplicationKnowledgeCommand toReindexCommand(UUID applicationId, UUID actorId) {
        return new ReindexApplicationKnowledgeCommand(applicationId, actorId);
    }

    public static ChatSessionResponse toResponse(ChatSessionResult result) {
        return new ChatSessionResponse(result.id(), result.userId(), result.applicationId(), result.title(), result.status(), result.createdAt(), result.updatedAt());
    }

    public static ChatMessageResponse toResponse(ChatMessageResult result) {
        return new ChatMessageResponse(result.id(), result.sessionId(), result.role(), result.content(), result.createdAt());
    }

    public static ChatSourceResponse toResponse(ChatSourceResult result) {
        return new ChatSourceResponse(result.chunkId(), result.applicationId(), result.applicationTitle(), result.sourceType(), result.sourceId(), result.sourceName(), result.submittedBy(), result.submittedByName(), result.submittedAt(), result.pageNumber(), result.fileUrl(), result.signedFileUrl(), result.signedFileUrlExpiresAt(), result.citationLabel(), result.chunkIndex(), result.score(), result.snippet());
    }

    public static ApplicationKnowledgeChunkResponse toResponse(ApplicationKnowledgeChunkResult result) {
        return new ApplicationKnowledgeChunkResponse(result.id(), result.applicationId(), result.applicationTitle(), result.sourceType(), result.sourceId(), result.sourceName(), result.submittedBy(), result.submittedByName(), result.submittedAt(), result.chunkIndex(), result.pageNumber(), result.embeddingModel(), result.indexedAt(), result.snippet());
    }

    public static ApplicationKnowledgeReindexResponse toResponse(ApplicationKnowledgeReindexResult result) {
        return new ApplicationKnowledgeReindexResponse(result.applicationId(), result.sourcesIndexed(), result.chunksIndexed(), result.embeddingModel(), result.indexedAt());
    }
}
