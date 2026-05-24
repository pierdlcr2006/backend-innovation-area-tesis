package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

public record ProjectDocumentStorageResult(
        String fileName,
        String fileUrl,
        String contentType,
        long size
) {
}
