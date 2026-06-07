package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.function.Consumer;
import java.util.List;

public interface ChatStreamingPort {

    void stream(ApplicationChatPrompt prompt, List<ApplicationChatMedia> media, Consumer<String> onToken, Consumer<Throwable> onError, Runnable onComplete);
}
