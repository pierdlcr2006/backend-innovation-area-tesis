package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSessionResult;

import java.util.List;
import java.util.UUID;

public interface ListProjectIntelligenceChatSessionsUseCase {

    List<ChatSessionResult> list(UUID actorId);

    List<ChatSessionResult> listByProject(UUID actorId, UUID projectId);
}
