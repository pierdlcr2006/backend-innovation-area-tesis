package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSessionResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.mapper.ProjectIntelligenceApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ListProjectIntelligenceChatSessionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ChatMemoryPort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListProjectIntelligenceChatSessionsService implements ListProjectIntelligenceChatSessionsUseCase {

    private final ChatMemoryPort chatMemory;

    public ListProjectIntelligenceChatSessionsService(ChatMemoryPort chatMemory) {
        this.chatMemory = chatMemory;
    }

    @Override
    public List<ChatSessionResult> list(UUID actorId) {
        return chatMemory.listSessions(actorId).stream()
                .map(ProjectIntelligenceApplicationMapper::toResult)
                .toList();
    }

    @Override
    public List<ChatSessionResult> listByProject(UUID actorId, UUID projectId) {
        return chatMemory.listSessionsByProjectId(actorId, projectId).stream()
                .map(ProjectIntelligenceApplicationMapper::toResult)
                .toList();
    }
}
