package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.StreamProjectChatCommand;

public interface StreamProjectIntelligenceChatUseCase {

    void stream(StreamProjectChatCommand command, ChatStreamSink sink);
}
