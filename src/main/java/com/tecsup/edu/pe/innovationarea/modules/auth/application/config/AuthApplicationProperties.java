package com.tecsup.edu.pe.innovationarea.modules.auth.application.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Set;

@ConfigurationProperties(prefix = "auth")
public record AuthApplicationProperties(
        Set<String> allowedEmailDomains,
        OAuth2 oauth2
) {

    public record OAuth2(String frontendCallbackUri, String failureRedirectUri) {
    }
}
