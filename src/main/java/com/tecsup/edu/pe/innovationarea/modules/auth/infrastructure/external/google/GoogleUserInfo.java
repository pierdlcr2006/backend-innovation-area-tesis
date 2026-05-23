package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.external.google;

public record GoogleUserInfo(
        String id,
        String email,
        String name,
        String pictureUrl
) {
}
