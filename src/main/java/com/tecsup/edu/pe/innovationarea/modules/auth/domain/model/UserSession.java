package com.tecsup.edu.pe.innovationarea.modules.auth.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;

import java.time.Instant;
import java.util.Set;

public record UserSession(
        String sessionId,
        UserId userId,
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
