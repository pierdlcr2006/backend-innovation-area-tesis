package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.StartChatSessionCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSessionResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.mapper.ProjectIntelligenceApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.StartProjectIntelligenceChatUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ChatMemoryPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatScopePort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatSession;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class StartProjectIntelligenceChatService implements StartProjectIntelligenceChatUseCase {

    private final ChatMemoryPort chatMemory;
    private final ProjectChatScopePort projectChatScope;
    private final Clock clock;

    public StartProjectIntelligenceChatService(ChatMemoryPort chatMemory, ProjectChatScopePort projectChatScope, Clock clock) {
        this.chatMemory = chatMemory;
        this.projectChatScope = projectChatScope;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ChatSessionResult start(StartChatSessionCommand command) {
        if (command.projectId() != null && !projectChatScope.existsActiveProject(command.projectId())) {
            throw new ResourceNotFoundException("AI_PROJECT_NOT_FOUND", "Project was not found for intelligence chat");
        }
        var session = ChatSession.create(command.actorId(), command.projectId(), command.title(), clock.instant());
        return ProjectIntelligenceApplicationMapper.toResult(chatMemory.saveSession(session));
    }
}
