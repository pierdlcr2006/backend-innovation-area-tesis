package com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ChatMessage(
        UUID id,
        UUID sessionId,
        ChatMessageRole role,
        String content,
        Instant createdAt
) {
    public ChatMessage {
        Objects.requireNonNull(id, "Chat message id is required");
        Objects.requireNonNull(sessionId, "Chat session id is required");
        Objects.requireNonNull(role, "Chat message role is required");
        content = requireContent(content);
        Objects.requireNonNull(createdAt, "Chat message creation date is required");
    }

    public static ChatMessage user(UUID sessionId, String content, Instant now) {
        return new ChatMessage(UUID.randomUUID(), sessionId, ChatMessageRole.USER, content, now);
    }

    public static ChatMessage assistant(UUID sessionId, String content, Instant now) {
        return new ChatMessage(UUID.randomUUID(), sessionId, ChatMessageRole.ASSISTANT, content, now);
    }

    private static String requireContent(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Chat message content is required");
        }
        return value.trim();
    }
}
