package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import java.io.InputStream;
import java.util.UUID;

public record ApplicationDocumentStorageRequest(
        UUID applicationId,
        String originalFileName,
        String contentType,
        long size,
        InputStream content
) {
}
