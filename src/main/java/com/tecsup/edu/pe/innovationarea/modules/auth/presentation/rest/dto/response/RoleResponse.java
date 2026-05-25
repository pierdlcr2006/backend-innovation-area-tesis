package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response;

import java.util.Set;

public record RoleResponse(
        String code,
        String name,
        String description,
        boolean active,
        Set<PermissionResponse> permissions
) {
}
