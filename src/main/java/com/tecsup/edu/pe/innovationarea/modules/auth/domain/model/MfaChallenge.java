package com.tecsup.edu.pe.innovationarea.modules.auth.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class MfaChallenge {

    private final UUID id;
    private final UserId userId;
    private final MfaChallengeStatus status;
    private final Instant expiresAt;
    private final int attempts;
    private final Instant createdAt;
    private final Instant verifiedAt;

    public MfaChallenge(
            UUID id,
            UserId userId,
            MfaChallengeStatus status,
            Instant expiresAt,
            int attempts,
            Instant createdAt,
            Instant verifiedAt
    ) {
        this.id = Objects.requireNonNull(id, "Challenge id is required");
        this.userId = Objects.requireNonNull(userId, "User id is required");
        this.status = Objects.requireNonNull(status, "Challenge status is required");
        this.expiresAt = Objects.requireNonNull(expiresAt, "Expiration date is required");
        this.attempts = attempts;
        this.createdAt = Objects.requireNonNull(createdAt, "Created at is required");
        this.verifiedAt = verifiedAt;
    }

    public static MfaChallenge create(UserId userId, Instant expiresAt, Instant now) {
        return new MfaChallenge(UUID.randomUUID(), userId, MfaChallengeStatus.PENDING, expiresAt, 0, now, null);
    }

    public void ensureUsable(Instant now, int maxAttempts) {
        if (status != MfaChallengeStatus.PENDING) {
            throw new BusinessException("AUTH_MFA_CHALLENGE_NOT_ACTIVE", "MFA challenge is not active");
        }
        if (!expiresAt.isAfter(now)) {
            throw new BusinessException("AUTH_MFA_CHALLENGE_EXPIRED", "MFA challenge has expired");
        }
        if (attempts >= maxAttempts) {
            throw new BusinessException("AUTH_MFA_TOO_MANY_ATTEMPTS", "MFA challenge has too many attempts");
        }
    }

    public MfaChallenge fail(Instant now, int maxAttempts) {
        MfaChallengeStatus nextStatus = attempts + 1 >= maxAttempts ? MfaChallengeStatus.FAILED : MfaChallengeStatus.PENDING;
        return new MfaChallenge(id, userId, nextStatus, expiresAt, attempts + 1, createdAt, null);
    }

    public MfaChallenge expire() {
        return new MfaChallenge(id, userId, MfaChallengeStatus.EXPIRED, expiresAt, attempts, createdAt, null);
    }

    public MfaChallenge verify(Instant now) {
        return new MfaChallenge(id, userId, MfaChallengeStatus.VERIFIED, expiresAt, attempts, createdAt, now);
    }

    public UUID id() {
        return id;
    }

    public UserId userId() {
        return userId;
    }

    public MfaChallengeStatus status() {
        return status;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    public int attempts() {
        return attempts;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant verifiedAt() {
        return verifiedAt;
    }
}
