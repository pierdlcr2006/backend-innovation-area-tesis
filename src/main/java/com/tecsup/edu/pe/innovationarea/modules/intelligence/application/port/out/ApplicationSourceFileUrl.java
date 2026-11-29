package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.time.Instant;

public record ApplicationSourceFileUrl(
        String signedUrl,
        Instant expiresAt
) {
}
