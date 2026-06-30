package com.tecsup.edu.pe.innovationarea.modules.auth.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class MfaRecoveryCode {

    private final UUID id;
    private final UserId userId;
    private final String codeHash;
    private final Instant usedAt;
    private final Instant createdAt;

    public MfaRecoveryCode(UUID id, UserId userId, String codeHash, Instant usedAt, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "Recovery code id is required");
        this.userId = Objects.requireNonNull(userId, "User id is required");
        this.codeHash = Objects.requireNonNull(codeHash, "Recovery code hash is required");
        this.usedAt = usedAt;
        this.createdAt = Objects.requireNonNull(createdAt, "Created at is required");
    }

    public static MfaRecoveryCode create(UserId userId, String codeHash, Instant now) {
        return new MfaRecoveryCode(UUID.randomUUID(), userId, codeHash, null, now);
    }

    public boolean unused() {
        return usedAt == null;
    }

    public UUID id() {
        return id;
    }

    public UserId userId() {
        return userId;
    }

    public String codeHash() {
        return codeHash;
    }

    public Instant usedAt() {
        return usedAt;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
