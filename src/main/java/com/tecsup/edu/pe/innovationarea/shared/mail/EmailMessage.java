package com.tecsup.edu.pe.innovationarea.shared.mail;

import java.util.Objects;

public record EmailMessage(
        String to,
        String subject,
        String htmlBody,
        String textBody
) {

    public EmailMessage {
        Objects.requireNonNull(to, "Email recipient is required");
        Objects.requireNonNull(subject, "Email subject is required");
        Objects.requireNonNull(textBody, "Email text body is required");
    }
}
