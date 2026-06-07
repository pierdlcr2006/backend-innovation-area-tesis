package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatMessageResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.mapper.ApplicationIntelligenceApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ListApplicationIntelligenceChatMessagesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ChatMemoryPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListApplicationIntelligenceChatMessagesService implements ListApplicationIntelligenceChatMessagesUseCase {

    private final ChatMemoryPort chatMemory;

    public ListApplicationIntelligenceChatMessagesService(ChatMemoryPort chatMemory) {
        this.chatMemory = chatMemory;
    }

    @Override
    public List<ChatMessageResult> list(UUID sessionId, UUID actorId) {
        var session = chatMemory.findSession(sessionId)
                .filter(value -> value.userId().equals(actorId))
                .orElseThrow(() -> new ResourceNotFoundException("AI_CHAT_SESSION_NOT_FOUND", "Chat session was not found"));
        return chatMemory.listMessages(session.id()).stream()
                .map(ApplicationIntelligenceApplicationMapper::toResult)
                .toList();
    }
}
