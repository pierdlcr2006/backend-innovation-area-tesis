package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result;

import java.util.Set;

public record RoleSummaryResult(
        String code,
        String name,
        Set<String> permissions
) {
}
