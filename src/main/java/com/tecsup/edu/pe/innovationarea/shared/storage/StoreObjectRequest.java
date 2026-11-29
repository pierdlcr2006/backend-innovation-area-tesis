package com.tecsup.edu.pe.innovationarea.shared.storage;

import java.io.InputStream;

public record StoreObjectRequest(
        String bucket,
        String objectKey,
        String contentType,
        long contentLength,
        InputStream content
) {
}
