package com.tecsup.edu.pe.innovationarea.modules.auth.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class PasswordResetToken {

    private final UUID id;
    private final UserId userId;
    private final String tokenHash;
    private final Instant expiresAt;
    private final Instant usedAt;
    private final String requestedIp;
    private final String userAgent;
    private final Instant createdAt;

    public PasswordResetToken(
            UUID id,
            UserId userId,
            String tokenHash,
            Instant expiresAt,
            Instant usedAt,
            String requestedIp,
            String userAgent,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id, "Password reset token id is required");
        this.userId = Objects.requireNonNull(userId, "User id is required");
        this.tokenHash = Objects.requireNonNull(tokenHash, "Token hash is required");
        this.expiresAt = Objects.requireNonNull(expiresAt, "Expiration date is required");
        this.usedAt = usedAt;
        this.requestedIp = requestedIp;
        this.userAgent = userAgent;
        this.createdAt = Objects.requireNonNull(createdAt, "Created at is required");
    }

    public static PasswordResetToken create(UserId userId, String tokenHash, Instant expiresAt, Instant now, String requestedIp, String userAgent) {
        return new PasswordResetToken(UUID.randomUUID(), userId, tokenHash, expiresAt, null, requestedIp, userAgent, now);
    }

    public void ensureUsable(Instant now) {
        if (usedAt != null) {
            throw new BusinessException("AUTH_PASSWORD_RESET_TOKEN_USED", "Password reset token has already been used");
        }
        if (!expiresAt.isAfter(now)) {
            throw new BusinessException("AUTH_PASSWORD_RESET_TOKEN_EXPIRED", "Password reset token has expired");
        }
    }

    public PasswordResetToken markUsed(Instant now) {
        return new PasswordResetToken(id, userId, tokenHash, expiresAt, now, requestedIp, userAgent, createdAt);
    }

    public UUID id() {
        return id;
    }

    public UserId userId() {
        return userId;
    }

    public String tokenHash() {
        return tokenHash;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    public Instant usedAt() {
        return usedAt;
    }

    public String requestedIp() {
        return requestedIp;
    }

    public String userAgent() {
        return userAgent;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
