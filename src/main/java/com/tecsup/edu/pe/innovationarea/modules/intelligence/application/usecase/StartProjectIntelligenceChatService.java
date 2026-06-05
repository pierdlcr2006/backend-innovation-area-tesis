package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.StartChatSessionCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSessionResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.mapper.ProjectIntelligenceApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.StartProjectIntelligenceChatUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ChatMemoryPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatSession;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class StartProjectIntelligenceChatService implements StartProjectIntelligenceChatUseCase {

    private final ChatMemoryPort chatMemory;
    private final Clock clock;

    public StartProjectIntelligenceChatService(ChatMemoryPort chatMemory, Clock clock) {
        this.chatMemory = chatMemory;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ChatSessionResult start(StartChatSessionCommand command) {
        var session = ChatSession.create(command.actorId(), command.title(), clock.instant());
        return ProjectIntelligenceApplicationMapper.toResult(chatMemory.saveSession(session));
    }
}
