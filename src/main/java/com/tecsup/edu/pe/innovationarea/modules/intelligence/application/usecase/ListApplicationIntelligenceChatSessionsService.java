package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSessionResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.mapper.ApplicationIntelligenceApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ListApplicationIntelligenceChatSessionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ChatMemoryPort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListApplicationIntelligenceChatSessionsService implements ListApplicationIntelligenceChatSessionsUseCase {

    private final ChatMemoryPort chatMemory;

    public ListApplicationIntelligenceChatSessionsService(ChatMemoryPort chatMemory) {
        this.chatMemory = chatMemory;
    }

    @Override
    public List<ChatSessionResult> list(UUID actorId) {
        return chatMemory.listSessions(actorId).stream()
                .map(ApplicationIntelligenceApplicationMapper::toResult)
                .toList();
    }

    @Override
    public List<ChatSessionResult> listByApplication(UUID actorId, UUID applicationId) {
        return chatMemory.listSessionsByApplicationId(actorId, applicationId).stream()
                .map(ApplicationIntelligenceApplicationMapper::toResult)
                .toList();
    }
}
