package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AssignRoleRequest(
        @NotBlank
        @Size(max = 60)
        String roleCode
) {
}
