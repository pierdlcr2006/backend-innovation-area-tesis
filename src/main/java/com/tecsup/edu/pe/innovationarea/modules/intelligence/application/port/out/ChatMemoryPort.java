package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatMessage;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatSession;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.RetrievedKnowledgeChunk;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatMemoryPort {

    ChatSession saveSession(ChatSession session);

    Optional<ChatSession> findSession(UUID sessionId);

    List<ChatSession> listSessions(UUID userId);

    List<ChatSession> listSessionsByApplicationId(UUID userId, UUID applicationId);

    ChatMessage saveMessage(ChatMessage message);

    List<ChatMessage> listMessages(UUID sessionId);

    List<ChatMessage> listRecentMessages(UUID sessionId, int limit);

    void saveRetrievalSources(UUID assistantMessageId, List<RetrievedKnowledgeChunk> chunks);
}
