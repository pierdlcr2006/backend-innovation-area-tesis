package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.StreamProjectChatCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.mapper.ProjectIntelligenceApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ChatStreamSink;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.StreamProjectIntelligenceChatUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ChatMemoryPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ChatStreamingPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.EmbeddingGenerationPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatPromptInput;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatPromptPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectKnowledgeSearchRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectKnowledgeVectorPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectPdfDocumentContentPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatMessage;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.KnowledgeSourceType;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.UUID;

@Service
public class StreamProjectIntelligenceChatService implements StreamProjectIntelligenceChatUseCase {

    private final ChatMemoryPort chatMemory;
    private final EmbeddingGenerationPort embeddingGeneration;
    private final ProjectKnowledgeVectorPort knowledgeVector;
    private final ProjectPdfDocumentContentPort pdfDocumentContentPort;
    private final ProjectChatPromptPort promptPort;
    private final ChatStreamingPort chatStreaming;
    private final IntelligenceChatProperties chatProperties;
    private final Clock clock;

    public StreamProjectIntelligenceChatService(ChatMemoryPort chatMemory, EmbeddingGenerationPort embeddingGeneration, ProjectKnowledgeVectorPort knowledgeVector, ProjectPdfDocumentContentPort pdfDocumentContentPort, ProjectChatPromptPort promptPort, ChatStreamingPort chatStreaming, IntelligenceChatProperties chatProperties, Clock clock) {
        this.chatMemory = chatMemory;
        this.embeddingGeneration = embeddingGeneration;
        this.knowledgeVector = knowledgeVector;
        this.pdfDocumentContentPort = pdfDocumentContentPort;
        this.promptPort = promptPort;
        this.chatStreaming = chatStreaming;
        this.chatProperties = chatProperties;
        this.clock = clock;
    }

    @Override
    public void stream(StreamProjectChatCommand command, ChatStreamSink sink) {
        if (command.question() == null || command.question().isBlank()) {
            throw new BusinessException("AI_EMPTY_QUESTION", "Question is required");
        }

        var session = chatMemory.findSession(command.sessionId())
                .filter(value -> value.userId().equals(command.actorId()))
                .orElseThrow(() -> new ResourceNotFoundException("AI_CHAT_SESSION_NOT_FOUND", "Chat session was not found"));

        chatMemory.saveMessage(ChatMessage.user(session.id(), command.question(), clock.instant()));

        UUID projectScope = resolveProjectScope(session.projectId(), command.projectId());
        var queryEmbedding = embeddingGeneration.embedQuery(command.question());
        var contextChunks = knowledgeVector.search(new ProjectKnowledgeSearchRequest(
                queryEmbedding,
                projectScope,
                normalize(command.campusCode()),
                chatProperties.maxContextChunks(),
                chatProperties.similarityThreshold()
        ));

        var recentMessages = chatMemory.listRecentMessages(session.id(), chatProperties.memoryWindow());
        var prompt = promptPort.compose(new ProjectChatPromptInput(command.question(), recentMessages, contextChunks));
        var pdfMedia = pdfDocumentContentPort.findChatMediaByDocumentIds(contextChunks.stream()
                .filter(chunk -> chunk.sourceType() == KnowledgeSourceType.PROJECT_DOCUMENT_PDF)
                .map(chunk -> chunk.sourceId())
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList());
        var answer = new StringBuilder();

        try {
            chatStreaming.stream(
                    prompt,
                    pdfMedia,
                    token -> {
                        answer.append(token);
                        sink.token(token);
                    },
                    sink::error,
                    () -> {
                        try {
                            var content = answer.toString().isBlank() ? "No response generated." : answer.toString();
                            var assistant = chatMemory.saveMessage(ChatMessage.assistant(session.id(), content, clock.instant()));
                            chatMemory.saveRetrievalSources(assistant.id(), contextChunks);
                            sink.sources(contextChunks.stream().map(ProjectIntelligenceApplicationMapper::toSourceResult).toList());
                            sink.done(assistant.id());
                        } catch (RuntimeException exception) {
                            sink.error(exception);
                        }
                    }
            );
        } catch (RuntimeException exception) {
            sink.error(exception);
        }
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static UUID resolveProjectScope(UUID sessionProjectId, UUID requestProjectId) {
        if (sessionProjectId != null && requestProjectId != null && !sessionProjectId.equals(requestProjectId)) {
            throw new BusinessException("AI_CHAT_PROJECT_SCOPE_MISMATCH", "Chat session is scoped to a different project");
        }
        return sessionProjectId != null ? sessionProjectId : requestProjectId;
    }
}
