package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.StreamApplicationChatCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.mapper.ApplicationIntelligenceApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ChatStreamSink;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.StreamApplicationIntelligenceChatUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ChatMemoryPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ChatStreamingPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.EmbeddingGenerationPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationChatPromptInput;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationChatPromptPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationChatScopePort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationKnowledgeSearchRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationKnowledgeVectorPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationPdfDocumentContentPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationPdfPageReference;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationSourceFileUrlPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatMessage;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.KnowledgeSourceType;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.RetrievedKnowledgeChunk;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.UUID;

@Service
public class StreamApplicationIntelligenceChatService implements StreamApplicationIntelligenceChatUseCase {

    private final ChatMemoryPort chatMemory;
    private final EmbeddingGenerationPort embeddingGeneration;
    private final ApplicationKnowledgeVectorPort knowledgeVector;
    private final ApplicationPdfDocumentContentPort pdfDocumentContentPort;
    private final ApplicationChatPromptPort promptPort;
    private final ApplicationChatScopePort applicationScopePort;
    private final ApplicationSourceFileUrlPort sourceFileUrlPort;
    private final ChatStreamingPort chatStreaming;
    private final IntelligenceChatProperties chatProperties;
    private final Clock clock;

    public StreamApplicationIntelligenceChatService(ChatMemoryPort chatMemory, EmbeddingGenerationPort embeddingGeneration, ApplicationKnowledgeVectorPort knowledgeVector, ApplicationPdfDocumentContentPort pdfDocumentContentPort, ApplicationChatPromptPort promptPort, ApplicationChatScopePort applicationScopePort, ApplicationSourceFileUrlPort sourceFileUrlPort, ChatStreamingPort chatStreaming, IntelligenceChatProperties chatProperties, Clock clock) {
        this.chatMemory = chatMemory;
        this.embeddingGeneration = embeddingGeneration;
        this.knowledgeVector = knowledgeVector;
        this.pdfDocumentContentPort = pdfDocumentContentPort;
        this.promptPort = promptPort;
        this.applicationScopePort = applicationScopePort;
        this.sourceFileUrlPort = sourceFileUrlPort;
        this.chatStreaming = chatStreaming;
        this.chatProperties = chatProperties;
        this.clock = clock;
    }

    @Override
    public void stream(StreamApplicationChatCommand command, ChatStreamSink sink) {
        if (command.question() == null || command.question().isBlank()) {
            throw new BusinessException("AI_EMPTY_QUESTION", "Question is required");
        }

        var session = chatMemory.findSession(command.sessionId())
                .filter(value -> value.userId().equals(command.actorId()))
                .orElseThrow(() -> new ResourceNotFoundException("AI_CHAT_SESSION_NOT_FOUND", "Chat session was not found"));

        UUID applicationScope = resolveApplicationScope(session.applicationId(), command.applicationId());
        if (applicationScope != null && !knowledgeVector.hasActiveChunksByApplicationId(applicationScope)) {
            throw new BusinessException("AI_APPLICATION_NOT_INDEXED", "Application knowledge has not been indexed yet. Run reindex before asking questions");
        }

        chatMemory.saveMessage(ChatMessage.user(session.id(), command.question(), clock.instant()));

        var queryEmbedding = embeddingGeneration.embedQuery(command.question());
        var contextChunks = knowledgeVector.search(new ApplicationKnowledgeSearchRequest(
                queryEmbedding,
                applicationScope,
                normalize(command.campusCode()),
                chatProperties.maxContextChunks(),
                chatProperties.similarityThreshold()
        ));

        var recentMessages = chatMemory.listRecentMessages(session.id(), chatProperties.memoryWindow());
        var applicationContext = applicationScope == null ? null : applicationScopePort.findContextByApplicationId(applicationScope).orElse(null);
        var prompt = promptPort.compose(new ApplicationChatPromptInput(command.question(), applicationContext, recentMessages, contextChunks));
        var pdfMedia = pdfDocumentContentPort.findChatPageMediaByReferences(contextChunks.stream()
                .filter(chunk -> chunk.sourceType() == KnowledgeSourceType.APPLICATION_DOCUMENT_PDF_PAGE)
                .filter(chunk -> chunk.sourceId() != null && chunk.pageNumber() != null && chunk.pageNumber() > 0)
                .map(chunk -> new ApplicationPdfPageReference(chunk.sourceId(), chunk.pageNumber()))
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

    private static UUID resolveApplicationScope(UUID sessionApplicationId, UUID requestApplicationId) {
        if (sessionApplicationId != null && requestApplicationId != null && !sessionApplicationId.equals(requestApplicationId)) {
            throw new BusinessException("AI_CHAT_APPLICATION_SCOPE_MISMATCH", "Chat session is scoped to a different application");
        }
        return sessionApplicationId != null ? sessionApplicationId : requestApplicationId;
    }

    private com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSourceResult toSourceResult(RetrievedKnowledgeChunk chunk) {
        String fileUrl = metadataText(chunk, "fileUrl");
        try {
            var signed = sourceFileUrlPort.resolve(chunk.applicationId(), chunk.sourceId(), fileUrl);
            if (signed.isPresent()) {
                return ApplicationIntelligenceApplicationMapper.toSourceResult(chunk, signed.get().signedUrl(), signed.get().expiresAt());
            }
        } catch (RuntimeException ignored) {
            // Source links are non-critical for chat completion; keep the original source metadata.
        }
        return ApplicationIntelligenceApplicationMapper.toSourceResult(chunk);
    }

    private static String metadataText(RetrievedKnowledgeChunk chunk, String key) {
        if (chunk.metadata() == null || chunk.metadata().isEmpty()) {
            return null;
        }
        Object value = chunk.metadata().get(key);
        return value == null ? null : value.toString();
    }
}
