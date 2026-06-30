package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public record MfaStatusResponse(
        @Schema(description = "Indica si MFA esta activo y verificado para el usuario.", example = "true")
        boolean enabled,

        @Schema(description = "Metodo MFA configurado. Actualmente solo se soporta TOTP.", example = "TOTP", allowableValues = "TOTP")
        String method,

        @Schema(description = "Fecha y hora en UTC en que MFA fue verificado por primera vez.", example = "2026-06-29T20:10:00Z")
        Instant verifiedAt,

        @Schema(description = "Indica si por politica institucional el usuario deberia tener MFA activo.", example = "true")
        boolean required
) {
}
