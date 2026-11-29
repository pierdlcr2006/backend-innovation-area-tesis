package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSourceResult;

import java.util.List;
import java.util.UUID;

public interface ChatStreamSink {

    void token(String token);

    void sources(List<ChatSourceResult> sources);

    void done(UUID assistantMessageId);

    void error(Throwable error);
}
