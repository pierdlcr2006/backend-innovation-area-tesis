package com.tecsup.edu.pe.innovationarea.shared.storage;

public record StoredObjectContent(
        String bucket,
        String objectKey,
        String contentType,
        long contentLength,
        byte[] content
) {
}
