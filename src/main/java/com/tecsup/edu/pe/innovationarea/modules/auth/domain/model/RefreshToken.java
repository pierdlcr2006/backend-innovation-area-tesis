package com.tecsup.edu.pe.innovationarea.modules.auth.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class RefreshToken {

    private final UUID id;
    private final UserId userId;
    private final String sessionId;
    private final String tokenHash;
    private final Instant expiresAt;
    private final Instant revokedAt;
    private final Instant createdAt;
    private final String createdByIp;
    private final String userAgent;

    public RefreshToken(UUID id, UserId userId, String sessionId, String tokenHash, Instant expiresAt, Instant revokedAt, Instant createdAt, String createdByIp, String userAgent) {
        this.id = Objects.requireNonNull(id, "Refresh token id is required");
        this.userId = Objects.requireNonNull(userId, "User id is required");
        this.sessionId = Objects.requireNonNull(sessionId, "Session id is required");
        this.tokenHash = Objects.requireNonNull(tokenHash, "Token hash is required");
        this.expiresAt = Objects.requireNonNull(expiresAt, "Expiration date is required");
        this.revokedAt = revokedAt;
        this.createdAt = Objects.requireNonNull(createdAt, "Created date is required");
        this.createdByIp = createdByIp;
        this.userAgent = userAgent;
    }

    public static RefreshToken create(UserId userId, String sessionId, String tokenHash, Instant expiresAt, Instant now, String ipAddress, String userAgent) {
        return new RefreshToken(UUID.randomUUID(), userId, sessionId, tokenHash, expiresAt, null, now, ipAddress, userAgent);
    }

    public boolean activeAt(Instant now) {
        return revokedAt == null && expiresAt.isAfter(now);
    }

    public RefreshToken revoke(Instant now) {
        return new RefreshToken(id, userId, sessionId, tokenHash, expiresAt, now, createdAt, createdByIp, userAgent);
    }

    public UUID id() {
        return id;
    }

    public UserId userId() {
        return userId;
    }

    public String sessionId() {
        return sessionId;
    }

    public String tokenHash() {
        return tokenHash;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    public Instant revokedAt() {
        return revokedAt;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public String createdByIp() {
        return createdByIp;
    }

    public String userAgent() {
        return userAgent;
    }
}
