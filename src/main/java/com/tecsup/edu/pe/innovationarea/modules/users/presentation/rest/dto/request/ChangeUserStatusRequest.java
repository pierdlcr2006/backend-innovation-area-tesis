package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Solicitud para cambiar el estado institucional del usuario.")
public record ChangeUserStatusRequest(
        @NotBlank
        @Pattern(regexp = "ACTIVE|INACTIVE|DISABLED")
        @Schema(
                description = "Nuevo estado administrativo. PENDING no se permite desde esta API porque esta reservado para activacion inicial de usuarios LOCAL creados sin contrasena.",
                allowableValues = {"ACTIVE", "INACTIVE", "DISABLED"},
                example = "DISABLED"
        )
        String status
) {
}
