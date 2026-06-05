package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ProjectKnowledgeSource;

public record ProjectPdfDocument(
        ProjectKnowledgeSource source,
        String contentType,
        byte[] content
) {
}
