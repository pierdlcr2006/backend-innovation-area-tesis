package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.Set;

@Schema(description = "Reemplazo total de permisos asignados a un rol.")
public record UpdateRolePermissionsRequest(
        @NotEmpty
        @Schema(description = "Lista completa de permisos activos que quedaran asignados al rol.", example = "[\"ROLE_READ\", \"USER_READ\"]")
        Set<@Pattern(regexp = "[A-Z0-9_]+") String> permissions
) {
}
