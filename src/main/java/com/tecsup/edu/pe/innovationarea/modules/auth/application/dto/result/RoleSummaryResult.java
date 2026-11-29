package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result;

public record RoleSummaryResult(
        String code,
        String name,
        String description,
        boolean active
) {
}
