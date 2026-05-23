package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
public record JwtConfigProperties(
        String secret,
        long accessTokenExpiration,
        long refreshTokenExpiration
) {
}
