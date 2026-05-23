package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command;

public record LoginCommand(
        String email,
        String password,
        String ipAddress,
        String userAgent
) {
}
