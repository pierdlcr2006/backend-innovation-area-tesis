package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.chat;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ChatStreamingPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationChatPrompt;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationChatMedia;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.content.Media;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Component
public class SpringAiChatStreamingAdapter implements ChatStreamingPort {

    private static final Logger log = LoggerFactory.getLogger(SpringAiChatStreamingAdapter.class);

    private final ChatClient chatClient;

    public SpringAiChatStreamingAdapter(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @Override
    public void stream(ApplicationChatPrompt prompt, List<ApplicationChatMedia> media, Consumer<String> onToken, Consumer<Throwable> onError, Runnable onComplete) {
        try {
            chatClient.prompt()
                    .system(prompt.systemPrompt())
                    .user(user -> {
                        user.text(prompt.userPrompt());
                        List<Media> attachments = media(media);
                        if (!attachments.isEmpty()) {
                            user.media(attachments.toArray(Media[]::new));
                        }
                    })
                    .stream()
                    .content()
                    .subscribe(onToken, error -> handleError(error, onError), () -> handleComplete(onComplete, onError));
        } catch (RuntimeException exception) {
            handleError(exception, onError);
        }
    }

    private void handleComplete(Runnable onComplete, Consumer<Throwable> onError) {
        try {
            onComplete.run();
        } catch (RuntimeException exception) {
            handleError(exception, onError);
        }
    }

    private void handleError(Throwable error, Consumer<Throwable> onError) {
        log.warn("Google GenAI chat stream failed. causeChain={}", causeChain(error), error);
        try {
            onError.accept(error);
        } catch (RuntimeException callbackException) {
            log.warn("Application intelligence chat error callback failed. causeChain={}", causeChain(callbackException), callbackException);
        }
    }

    private List<Media> media(List<ApplicationChatMedia> media) {
        if (media == null || media.isEmpty()) {
            return List.of();
        }
        return media.stream()
                .filter(item -> item.content() != null && item.content().length > 0)
                .map(item -> Media.builder()
                        .mimeType(MimeTypeUtils.parseMimeType(item.contentType()))
                        .name(safeName(item.name()))
                        .data(item.content())
                        .build())
                .toList();
    }

    private static String safeName(String value) {
        if (value == null || value.isBlank()) {
            return "application-document-pdf";
        }
        String sanitized = value.replaceAll("[^a-zA-Z0-9 ._()\\[\\]-]", " ").replaceAll("\\s+", " ").trim();
        return sanitized.isBlank() ? "application-document-pdf" : sanitized;
    }

    private static String causeChain(Throwable error) {
        List<String> messages = new ArrayList<>();
        Throwable current = error;
        while (current != null && messages.size() < 8) {
            messages.add(current.getClass().getSimpleName() + ": " + current.getMessage());
            current = current.getCause();
        }
        return String.join(" -> ", messages);
    }
}
