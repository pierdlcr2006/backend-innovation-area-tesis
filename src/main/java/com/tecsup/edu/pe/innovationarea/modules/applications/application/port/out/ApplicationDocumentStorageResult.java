package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

public record ApplicationDocumentStorageResult(
        String fileName,
        String fileUrl,
        String contentType,
        long size
) {
}
