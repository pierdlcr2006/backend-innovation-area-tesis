package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSessionResult;

import java.util.List;
import java.util.UUID;

public interface ListApplicationIntelligenceChatSessionsUseCase {

    List<ChatSessionResult> list(UUID actorId);

    List<ChatSessionResult> listByApplication(UUID actorId, UUID applicationId);
}
