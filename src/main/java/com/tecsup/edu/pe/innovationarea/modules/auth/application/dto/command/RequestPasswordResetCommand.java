package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command;

public record RequestPasswordResetCommand(
        String email,
        String ipAddress,
        String userAgent
) {
}
