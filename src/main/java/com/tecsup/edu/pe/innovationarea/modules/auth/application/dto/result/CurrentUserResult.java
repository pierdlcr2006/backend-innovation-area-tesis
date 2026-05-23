package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result;

import java.util.Set;

public record CurrentUserResult(
        String id,
        String email,
        String fullName,
        Set<String> roles,
        Set<String> permissions
) {
}
