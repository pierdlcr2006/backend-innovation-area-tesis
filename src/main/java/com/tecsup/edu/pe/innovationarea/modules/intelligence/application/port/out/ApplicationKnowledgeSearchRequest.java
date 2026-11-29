package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.List;
import java.util.UUID;

public record ApplicationKnowledgeSearchRequest(
        List<Double> embedding,
        UUID applicationId,
        String campusCode,
        int limit,
        double minimumScore
) {
}
