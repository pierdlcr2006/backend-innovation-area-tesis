package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result;

public record AuthResult(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        CurrentUserResult user
) {
}
