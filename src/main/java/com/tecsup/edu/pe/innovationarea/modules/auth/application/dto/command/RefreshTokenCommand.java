package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command;

public record RefreshTokenCommand(
        String refreshToken,
        String ipAddress,
        String userAgent
) {
}
