package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @Schema(description = "Token recibido por correo en el enlace de recuperacion.", example = "uKwWf3P0LwRk...")
        @NotBlank
        String token,

        @Schema(description = "Nueva contrasena. Debe tener minimo 10 caracteres, mayuscula, minuscula y numero.", example = "NuevaClave123")
        @NotBlank
        @Size(min = 10)
        String newPassword
) {
}
