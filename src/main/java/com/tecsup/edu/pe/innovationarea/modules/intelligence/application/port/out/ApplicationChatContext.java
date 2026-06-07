package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.UUID;
import java.util.List;

public record ApplicationChatContext(
        UUID applicationId,
        String applicationTitle,
        String description,
        String executiveSummary,
        String status,
        String campusCode,
        String careerCode,
        String innovationLineCode,
        String innovationLineName,
        String innovationLineDescription,
        List<ApplicationChatDocumentContext> documents
) {
}
