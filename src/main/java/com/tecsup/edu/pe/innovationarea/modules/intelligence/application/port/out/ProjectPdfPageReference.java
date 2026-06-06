package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.UUID;

public record ProjectPdfPageReference(
        UUID documentId,
        int pageNumber
) {
}
