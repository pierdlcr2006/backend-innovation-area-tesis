package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatMessageResult;

import java.util.List;
import java.util.UUID;

public interface ListApplicationIntelligenceChatMessagesUseCase {

    List<ChatMessageResult> list(UUID sessionId, UUID actorId);
}
