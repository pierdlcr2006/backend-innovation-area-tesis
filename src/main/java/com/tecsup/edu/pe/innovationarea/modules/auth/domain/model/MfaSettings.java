package com.tecsup.edu.pe.innovationarea.modules.auth.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;

import java.time.Instant;
import java.util.Objects;

public class MfaSettings {

    private final UserId userId;
    private final boolean enabled;
    private final MfaMethod method;
    private final String encryptedSecret;
    private final Instant verifiedAt;
    private final Instant createdAt;
    private final Instant updatedAt;

    public MfaSettings(
            UserId userId,
            boolean enabled,
            MfaMethod method,
            String encryptedSecret,
            Instant verifiedAt,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.userId = Objects.requireNonNull(userId, "User id is required");
        this.enabled = enabled;
        this.method = Objects.requireNonNull(method, "MFA method is required");
        this.encryptedSecret = Objects.requireNonNull(encryptedSecret, "Encrypted MFA secret is required");
        this.verifiedAt = verifiedAt;
        this.createdAt = Objects.requireNonNull(createdAt, "Created at is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Updated at is required");
    }

    public static MfaSettings unverifiedTotp(UserId userId, String encryptedSecret, Instant now) {
        return new MfaSettings(userId, false, MfaMethod.TOTP, encryptedSecret, null, now, now);
    }

    public MfaSettings verify(Instant now) {
        return new MfaSettings(userId, true, method, encryptedSecret, now, createdAt, now);
    }

    public MfaSettings disable(Instant now) {
        return new MfaSettings(userId, false, method, encryptedSecret, verifiedAt, createdAt, now);
    }

    public boolean verified() {
        return enabled && verifiedAt != null;
    }

    public UserId userId() {
        return userId;
    }

    public boolean enabled() {
        return enabled;
    }

    public MfaMethod method() {
        return method;
    }

    public String encryptedSecret() {
        return encryptedSecret;
    }

    public Instant verifiedAt() {
        return verifiedAt;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
