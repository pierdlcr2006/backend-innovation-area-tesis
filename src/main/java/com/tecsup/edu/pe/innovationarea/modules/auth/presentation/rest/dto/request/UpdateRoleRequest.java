package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos editables de un rol institucional. El codigo del rol no se modifica.")
public record UpdateRoleRequest(
        @NotBlank
        @Size(max = 120)
        @Schema(description = "Nombre visible del rol.", example = "Comite Evaluador")
        String name,

        @Size(max = 250)
        @Schema(description = "Descripcion funcional del rol.", example = "Rol para evaluar postulaciones institucionales.")
        String description
) {
}
