package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Solicitud de correo para recuperacion o activacion de cuenta local.")
public record ForgotPasswordRequest(
        @Schema(description = "Correo del usuario local. Para usuarios pendientes reenvia el enlace de activacion.", example = "externo@example.com")
        @NotBlank
        @Email
        String email
) {
}
