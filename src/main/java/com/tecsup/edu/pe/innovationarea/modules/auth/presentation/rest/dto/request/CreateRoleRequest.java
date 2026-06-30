package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

@Schema(description = "Datos para crear un rol institucional con permisos asignados.")
public record CreateRoleRequest(
        @NotBlank
        @Pattern(regexp = "[A-Z0-9_]+")
        @Size(max = 60)
        @Schema(description = "Codigo unico del rol. Se recomienda usar mayusculas y guion bajo.", example = "PROJECT_REVIEWER")
        String code,

        @NotBlank
        @Size(max = 120)
        @Schema(description = "Nombre visible del rol.", example = "Revisor de Proyectos")
        String name,

        @Size(max = 250)
        @Schema(description = "Descripcion funcional del rol.", example = "Rol para revisar postulaciones y proyectos de innovacion.")
        String description,

        @NotEmpty
        @Schema(description = "Permisos activos que tendra el rol.", example = "[\"APPLICATION_REVIEW\", \"APPLICATION_READ\"]")
        Set<@Pattern(regexp = "[A-Z0-9_]+") String> permissions
) {
}
