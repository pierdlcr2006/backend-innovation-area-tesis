package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AssignRoleRequest(
        @Schema(description = "Codigo del rol existente que se asignara al usuario.", example = "APPLICANT")
        @NotBlank
        @Size(max = 60)
        String roleCode
) {
}
