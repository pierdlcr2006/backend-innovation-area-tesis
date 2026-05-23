package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result;

public record TokenResult(
        String token,
        long expiresIn
) {
}
