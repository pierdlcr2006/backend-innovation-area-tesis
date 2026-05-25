package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result;

import java.util.Set;

public record RoleResult(
        String code,
        String name,
        String description,
        boolean active,
        Set<PermissionResult> permissions
) {
}
