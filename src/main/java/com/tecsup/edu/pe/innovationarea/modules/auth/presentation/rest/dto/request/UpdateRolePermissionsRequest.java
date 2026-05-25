package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.Set;

public record UpdateRolePermissionsRequest(
        @NotEmpty
        Set<@Pattern(regexp = "[A-Z0-9_]+") String> permissions
) {
}
