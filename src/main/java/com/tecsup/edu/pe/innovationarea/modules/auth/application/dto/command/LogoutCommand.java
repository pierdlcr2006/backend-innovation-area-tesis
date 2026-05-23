package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command;

public record LogoutCommand(
        String userId,
        String sessionId,
        String refreshToken
) {
}
