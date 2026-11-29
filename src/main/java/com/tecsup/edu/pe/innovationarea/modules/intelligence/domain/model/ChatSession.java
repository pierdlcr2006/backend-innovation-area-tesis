package com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ChatSession(
        UUID id,
        UUID userId,
        UUID applicationId,
        String title,
        ChatSessionStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public ChatSession {
        Objects.requireNonNull(id, "Chat session id is required");
        Objects.requireNonNull(userId, "Chat session user is required");
        title = normalizeTitle(title);
        Objects.requireNonNull(status, "Chat session status is required");
        Objects.requireNonNull(createdAt, "Chat session creation date is required");
        Objects.requireNonNull(updatedAt, "Chat session update date is required");
    }

    public static ChatSession create(UUID userId, String title, Instant now) {
        return create(userId, null, title, now);
    }

    public static ChatSession create(UUID userId, UUID applicationId, String title, Instant now) {
        return new ChatSession(UUID.randomUUID(), userId, applicationId, title, ChatSessionStatus.ACTIVE, now, now);
    }

    private static String normalizeTitle(String value) {
        if (value == null || value.isBlank()) {
            return "Application intelligence chat";
        }
        String trimmed = value.trim();
        return trimmed.length() > 180 ? trimmed.substring(0, 180) : trimmed;
    }
}
