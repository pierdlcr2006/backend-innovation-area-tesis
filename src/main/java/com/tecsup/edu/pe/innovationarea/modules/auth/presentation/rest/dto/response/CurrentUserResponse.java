package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response;

import java.util.Set;

public record CurrentUserResponse(
        String id,
        String email,
        String fullName,
        Set<String> roles,
        Set<String> permissions
) {
}
