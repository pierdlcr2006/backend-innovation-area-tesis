package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.redis.model;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record RedisUserSession(
        String sessionId,
        UUID userId,
        String email,
        Set<String> roles,
        Set<String> permissions,
        String ipAddress,
        String userAgent,
        Instant createdAt,
        Instant expiresAt,
        boolean active
) {
}
