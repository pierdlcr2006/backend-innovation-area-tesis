package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record VerifyMfaChallengeRequest(
        @Schema(description = "Identificador del challenge devuelto por /v1/auth/login cuando mfaRequired=true.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        @NotNull
        UUID challengeId,

        @Schema(description = "Codigo TOTP de 6 digitos o recovery code de un solo uso.", example = "123456")
        @NotBlank
        String code
) {
}
