package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record AuthResult(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        CurrentUserResult user,
        boolean mfaRequired,
        UUID mfaChallengeId,
        Instant mfaExpiresAt
) {

    public static AuthResult authenticated(String accessToken, String refreshToken, long expiresIn, CurrentUserResult user) {
        return new AuthResult(accessToken, refreshToken, "Bearer", expiresIn, user, false, null, null);
    }

    public static AuthResult mfaRequired(UUID challengeId, Instant expiresAt) {
        return new AuthResult(null, null, null, 0, null, true, challengeId, expiresAt);
    }
}
