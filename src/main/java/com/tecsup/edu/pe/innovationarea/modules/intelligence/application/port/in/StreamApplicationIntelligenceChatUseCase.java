package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.StreamApplicationChatCommand;

public interface StreamApplicationIntelligenceChatUseCase {

    void stream(StreamApplicationChatCommand command, ChatStreamSink sink);
}
