package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record MessageResponse(
        @Schema(description = "Mensaje funcional para el frontend.", example = "Si el correo existe, enviaremos instrucciones de recuperacion.")
        String message
) {
}
