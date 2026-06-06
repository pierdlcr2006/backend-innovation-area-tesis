package com.tecsup.edu.pe.innovationarea.shared.storage;

import java.time.Duration;

public record PresignReadObjectRequest(
        String bucket,
        String objectKey,
        Duration ttl
) {
}
