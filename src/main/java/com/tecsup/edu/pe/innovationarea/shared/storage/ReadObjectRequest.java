package com.tecsup.edu.pe.innovationarea.shared.storage;

public record ReadObjectRequest(
        String bucket,
        String objectKey
) {
}
