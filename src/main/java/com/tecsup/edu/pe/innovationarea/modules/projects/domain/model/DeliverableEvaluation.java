package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record DeliverableEvaluation(UUID id, UUID deliverableId, UUID projectId, UUID documentId,
                                    int revision, UUID mentorId,
                                    UUID rubricId, BigDecimal totalScore, String generalComment,
                                    ProjectDeliverable.Status decision, List<ProjectRubric.Score> scores,
                                    Instant createdAt) {
    public DeliverableEvaluation {
        scores = List.copyOf(scores);
    }
}
