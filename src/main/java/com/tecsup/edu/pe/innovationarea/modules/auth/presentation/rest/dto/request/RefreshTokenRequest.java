package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
        @NotBlank
        String refreshToken
) {
}
