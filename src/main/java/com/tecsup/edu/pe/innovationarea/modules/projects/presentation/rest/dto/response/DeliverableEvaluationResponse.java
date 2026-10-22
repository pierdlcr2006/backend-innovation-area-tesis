package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.DeliverableEvaluation;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Schema(description = "Evaluación con calificaciones por criterio y nota ponderada calculada por el servidor")
public record DeliverableEvaluationResponse(UUID id, UUID deliverableId, UUID projectId, UUID documentId,
                                            int revision, UUID mentorId,
                                            UUID rubricId, BigDecimal totalScore, String generalComment,
                                            String decision, List<CriterionScoreResponse> criteria, Instant createdAt) {
    public record CriterionScoreResponse(UUID criterionId, BigDecimal score, String comment) {
    }

    public static DeliverableEvaluationResponse from(DeliverableEvaluation evaluation) {
        return new DeliverableEvaluationResponse(evaluation.id(), evaluation.deliverableId(),
                evaluation.projectId(), evaluation.documentId(), evaluation.revision(),
                evaluation.mentorId(), evaluation.rubricId(), evaluation.totalScore(),
                evaluation.generalComment(), evaluation.decision().name(), evaluation.scores().stream()
                .map(score -> new CriterionScoreResponse(score.criterionId(), score.score(), score.comment()))
                .toList(), evaluation.createdAt());
    }
}
