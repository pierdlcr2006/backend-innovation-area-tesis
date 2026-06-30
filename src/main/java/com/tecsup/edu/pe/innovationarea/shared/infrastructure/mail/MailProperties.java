package com.tecsup.edu.pe.innovationarea.shared.infrastructure.mail;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "shared.mail")
public record MailProperties(
        String provider,
        String fromEmail,
        String fromName,
        String replyTo,
        String region
) {

    public MailProperties {
        provider = provider == null || provider.isBlank() ? "log" : provider.trim().toLowerCase();
        fromEmail = fromEmail == null || fromEmail.isBlank() ? "no-reply@tecsup.edu.pe" : fromEmail.trim();
        fromName = fromName == null || fromName.isBlank() ? "TECSUP Innovacion" : fromName.trim();
        replyTo = replyTo == null || replyTo.isBlank() ? null : replyTo.trim();
        region = region == null || region.isBlank() ? "us-east-1" : region.trim();
    }

    public String formattedFrom() {
        return fromName + " <" + fromEmail + ">";
    }
}
