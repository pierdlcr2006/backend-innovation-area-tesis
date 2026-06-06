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
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatScopePort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectKnowledgeSearchRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectKnowledgeVectorPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectPdfDocumentContentPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectPdfPageReference;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectSourceFileUrlPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatMessage;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.KnowledgeSourceType;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.RetrievedKnowledgeChunk;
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
    private final ProjectChatScopePort projectScopePort;
    private final ProjectSourceFileUrlPort sourceFileUrlPort;
    private final ChatStreamingPort chatStreaming;
    private final IntelligenceChatProperties chatProperties;
    private final Clock clock;

    public StreamProjectIntelligenceChatService(ChatMemoryPort chatMemory, EmbeddingGenerationPort embeddingGeneration, ProjectKnowledgeVectorPort knowledgeVector, ProjectPdfDocumentContentPort pdfDocumentContentPort, ProjectChatPromptPort promptPort, ProjectChatScopePort projectScopePort, ProjectSourceFileUrlPort sourceFileUrlPort, ChatStreamingPort chatStreaming, IntelligenceChatProperties chatProperties, Clock clock) {
        this.chatMemory = chatMemory;
        this.embeddingGeneration = embeddingGeneration;
        this.knowledgeVector = knowledgeVector;
        this.pdfDocumentContentPort = pdfDocumentContentPort;
        this.promptPort = promptPort;
        this.projectScopePort = projectScopePort;
        this.sourceFileUrlPort = sourceFileUrlPort;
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
        var projectContext = projectScope == null ? null : projectScopePort.findContextByProjectId(projectScope).orElse(null);
        var prompt = promptPort.compose(new ProjectChatPromptInput(command.question(), projectContext, recentMessages, contextChunks));
        var pdfMedia = pdfDocumentContentPort.findChatPageMediaByReferences(contextChunks.stream()
                .filter(chunk -> chunk.sourceType() == KnowledgeSourceType.PROJECT_DOCUMENT_PDF_PAGE)
                .filter(chunk -> chunk.sourceId() != null && chunk.pageNumber() != null && chunk.pageNumber() > 0)
                .map(chunk -> new ProjectPdfPageReference(chunk.sourceId(), chunk.pageNumber()))
                .distinct()
                .limit(chatProperties.maxPdfMediaPerQuestion())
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
                            sink.sources(contextChunks.stream().map(this::toSourceResult).toList());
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

    private com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSourceResult toSourceResult(RetrievedKnowledgeChunk chunk) {
        String fileUrl = metadataText(chunk, "fileUrl");
        try {
            var signed = sourceFileUrlPort.resolve(chunk.projectId(), chunk.sourceId(), fileUrl);
            if (signed.isPresent()) {
                return ProjectIntelligenceApplicationMapper.toSourceResult(chunk, signed.get().signedUrl(), signed.get().expiresAt());
            }
        } catch (RuntimeException ignored) {
            // Source links are non-critical for chat completion; keep the original source metadata.
        }
        return ProjectIntelligenceApplicationMapper.toSourceResult(chunk);
    }

    private static String metadataText(RetrievedKnowledgeChunk chunk, String key) {
        if (chunk.metadata() == null || chunk.metadata().isEmpty()) {
            return null;
        }
        Object value = chunk.metadata().get(key);
        return value == null ? null : value.toString();
    }
}
