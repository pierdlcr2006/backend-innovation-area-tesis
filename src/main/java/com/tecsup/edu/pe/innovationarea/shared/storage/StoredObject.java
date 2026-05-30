package com.tecsup.edu.pe.innovationarea.shared.storage;

public record StoredObject(
        String bucket,
        String objectKey,
        String url,
        String contentType,
        long contentLength
) {
}
