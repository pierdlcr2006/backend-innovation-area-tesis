package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.time.Instant;

public record ProjectSourceFileUrl(
        String signedUrl,
        Instant expiresAt
) {
}
