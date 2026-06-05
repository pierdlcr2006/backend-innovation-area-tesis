package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.List;
import java.util.UUID;

public record ProjectKnowledgeSearchRequest(
        List<Double> embedding,
        UUID projectId,
        String campusCode,
        int limit,
        double minimumScore
) {
}
