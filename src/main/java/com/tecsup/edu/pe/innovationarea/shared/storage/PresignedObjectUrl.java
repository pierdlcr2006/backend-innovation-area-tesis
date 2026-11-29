package com.tecsup.edu.pe.innovationarea.shared.storage;

import java.time.Instant;

public record PresignedObjectUrl(
        String bucket,
        String objectKey,
        String url,
        Instant expiresAt
) {
}
