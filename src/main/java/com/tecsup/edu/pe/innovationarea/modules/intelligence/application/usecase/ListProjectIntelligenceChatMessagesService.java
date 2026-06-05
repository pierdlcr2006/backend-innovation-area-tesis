package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatMessageResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.mapper.ProjectIntelligenceApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ListProjectIntelligenceChatMessagesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ChatMemoryPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListProjectIntelligenceChatMessagesService implements ListProjectIntelligenceChatMessagesUseCase {

    private final ChatMemoryPort chatMemory;

    public ListProjectIntelligenceChatMessagesService(ChatMemoryPort chatMemory) {
        this.chatMemory = chatMemory;
    }

    @Override
    public List<ChatMessageResult> list(UUID sessionId, UUID actorId) {
        var session = chatMemory.findSession(sessionId)
                .filter(value -> value.userId().equals(actorId))
                .orElseThrow(() -> new ResourceNotFoundException("AI_CHAT_SESSION_NOT_FOUND", "Chat session was not found"));
        return chatMemory.listMessages(session.id()).stream()
                .map(ProjectIntelligenceApplicationMapper::toResult)
                .toList();
    }
}
