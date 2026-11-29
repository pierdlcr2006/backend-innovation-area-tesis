package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.StartChatSessionCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSessionResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.mapper.ApplicationIntelligenceApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.StartApplicationIntelligenceChatUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ChatMemoryPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationChatScopePort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationKnowledgeVectorPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatSession;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class StartApplicationIntelligenceChatService implements StartApplicationIntelligenceChatUseCase {

    private final ChatMemoryPort chatMemory;
    private final ApplicationChatScopePort applicationChatScope;
    private final ApplicationKnowledgeVectorPort knowledgeVector;
    private final Clock clock;

    public StartApplicationIntelligenceChatService(ChatMemoryPort chatMemory, ApplicationChatScopePort applicationChatScope, ApplicationKnowledgeVectorPort knowledgeVector, Clock clock) {
        this.chatMemory = chatMemory;
        this.applicationChatScope = applicationChatScope;
        this.knowledgeVector = knowledgeVector;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ChatSessionResult start(StartChatSessionCommand command) {
        if (command.applicationId() != null && !applicationChatScope.existsApplication(command.applicationId())) {
            throw new ResourceNotFoundException("AI_APPLICATION_NOT_FOUND", "Application was not found for intelligence chat");
        }
        if (command.applicationId() != null && !knowledgeVector.hasActiveChunksByApplicationId(command.applicationId())) {
            throw new BusinessException("AI_APPLICATION_NOT_INDEXED", "Application knowledge has not been indexed yet. Run reindex before starting the chat");
        }
        var session = ChatSession.create(command.actorId(), command.applicationId(), command.title(), clock.instant());
        return ApplicationIntelligenceApplicationMapper.toResult(chatMemory.saveSession(session));
    }
}
