package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response;

import java.util.Set;

public record RoleSummaryResponse(
        String code,
        String name,
        Set<String> permissions
) {
}
