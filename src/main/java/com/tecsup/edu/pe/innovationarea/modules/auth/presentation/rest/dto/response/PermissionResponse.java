package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response;

public record PermissionResponse(
        String code,
        String module,
        String description
) {
}
