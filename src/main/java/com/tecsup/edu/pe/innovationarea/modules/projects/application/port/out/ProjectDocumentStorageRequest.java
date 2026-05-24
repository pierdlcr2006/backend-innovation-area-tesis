package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.io.InputStream;
import java.util.UUID;

public record ProjectDocumentStorageRequest(
        UUID projectId,
        String originalFileName,
        String contentType,
        long size,
        InputStream content
) {
}
