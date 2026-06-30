package com.tecsup.edu.pe.innovationarea.modules.auth.application.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Set;

@ConfigurationProperties(prefix = "auth")
public record AuthApplicationProperties(
        Set<String> allowedEmailDomains,
        OAuth2 oauth2,
        Mfa mfa
) {

    public AuthApplicationProperties {
        if (mfa == null) {
            mfa = new Mfa(true, Set.of("SUPER_ADMIN", "ADMIN", "INNOVATION_ADMIN"), 5, 5, "TECSUP Innovation", "test-mfa-encryption-key-change-me-at-least-32");
        }
    }

    public record OAuth2(String frontendCallbackUri, String failureRedirectUri) {
    }

    public record Mfa(
            boolean enabled,
            Set<String> requiredRoles,
            long challengeTtlMinutes,
            int maxAttempts,
            String issuer,
            String encryptionKey
    ) {
    }
}
