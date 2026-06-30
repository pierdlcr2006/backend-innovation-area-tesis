package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(
        @Schema(description = "Correo institucional o local registrado en el sistema.", example = "admin@tecsup.edu.pe")
        @NotBlank
        @Email
        String email
) {
}
