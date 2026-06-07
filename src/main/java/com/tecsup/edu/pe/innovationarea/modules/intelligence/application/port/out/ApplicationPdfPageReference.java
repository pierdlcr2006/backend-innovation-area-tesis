package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.UUID;

public record ApplicationPdfPageReference(
        UUID documentId,
        int pageNumber
) {
}
