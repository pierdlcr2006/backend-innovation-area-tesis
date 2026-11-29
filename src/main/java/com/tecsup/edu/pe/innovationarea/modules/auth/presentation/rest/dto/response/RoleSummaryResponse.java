package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response;

public record RoleSummaryResponse(
        String code,
        String name,
        String description,
        boolean active
) {
}
