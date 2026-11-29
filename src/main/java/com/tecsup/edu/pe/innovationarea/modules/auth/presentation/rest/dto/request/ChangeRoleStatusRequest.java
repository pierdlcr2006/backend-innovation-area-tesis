package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Cambio de estado operativo de un rol.")
public record ChangeRoleStatusRequest(
        @NotNull
        @Schema(description = "true para activar el rol, false para desactivarlo.", example = "false")
        Boolean active
) {
}
