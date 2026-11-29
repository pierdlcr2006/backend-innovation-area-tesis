package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record AuthResponse(
        @Schema(description = "JWT access token. Es null cuando el login requiere MFA pendiente.", example = "eyJhbGciOiJIUzI1NiJ9...")
        String accessToken,

        @Schema(description = "Refresh token opaco. Es null cuando el login requiere MFA pendiente.")
        String refreshToken,

        @Schema(description = "Tipo de token emitido.", example = "Bearer")
        String tokenType,

        @Schema(description = "Tiempo de vida del access token en segundos.", example = "900")
        long expiresIn,

        @Schema(description = "Usuario autenticado. Es null cuando el login requiere MFA pendiente.")
        CurrentUserResponse user,

        @Schema(description = "Indica si el login local requiere completar el segundo factor antes de emitir JWT.", example = "true")
        boolean mfaRequired,

        @Schema(description = "Identificador del challenge MFA que debe enviarse a /v1/auth/mfa/challenge/verify.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID mfaChallengeId,

        @Schema(description = "Fecha y hora UTC en que expira el challenge MFA.", example = "2026-06-29T20:10:00Z")
        Instant mfaExpiresAt
) {
}
