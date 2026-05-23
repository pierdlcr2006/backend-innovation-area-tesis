package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "cors")
public record CorsConfigProperties(
        List<String> allowedOrigins
) {
}
