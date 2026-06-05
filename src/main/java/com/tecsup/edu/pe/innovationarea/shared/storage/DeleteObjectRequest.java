package com.tecsup.edu.pe.innovationarea.shared.storage;

public record DeleteObjectRequest(
        String bucket,
        String objectKey
) {
}
