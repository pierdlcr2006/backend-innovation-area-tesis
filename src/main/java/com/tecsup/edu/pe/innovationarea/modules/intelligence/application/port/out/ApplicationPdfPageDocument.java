package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ApplicationKnowledgeSource;

public record ApplicationPdfPageDocument(
        ApplicationKnowledgeSource source,
        int pageNumber,
        String contentType,
        byte[] content
) {
}
