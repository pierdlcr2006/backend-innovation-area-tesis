package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.util.List;
import java.util.UUID;

public record DeliverableAiReview(String summary, boolean partial, List<Criterion> criteria) {
    public record Criterion(UUID id, String name, int weightPercent, String evidence, String nextStep) { }
}
