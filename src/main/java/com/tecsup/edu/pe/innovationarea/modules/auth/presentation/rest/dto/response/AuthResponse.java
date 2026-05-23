package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        CurrentUserResponse user
) {
}
