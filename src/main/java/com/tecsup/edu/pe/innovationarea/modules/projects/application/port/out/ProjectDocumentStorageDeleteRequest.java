package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.util.UUID;

public record ProjectDocumentStorageDeleteRequest(
        UUID projectId,
        String fileName,
        String fileUrl
) {
}
