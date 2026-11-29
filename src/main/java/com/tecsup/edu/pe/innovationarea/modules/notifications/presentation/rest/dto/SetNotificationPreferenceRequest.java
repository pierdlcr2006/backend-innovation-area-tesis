package com.tecsup.edu.pe.innovationarea.modules.notifications.presentation.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record SetNotificationPreferenceRequest(
        @Schema(description = "Si es false, no se guardarán ni enviarán nuevos avisos en la plataforma/SSE de este evento. No modifica los correos transaccionales.", example = "true")
        @NotNull Boolean enabled
) {
}
