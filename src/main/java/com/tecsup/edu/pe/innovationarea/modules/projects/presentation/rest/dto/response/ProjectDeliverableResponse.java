package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.DeliverableView;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Entregable de un hito; id coincide con el ID del hito y siempre aparece aunque esté pendiente")
public record ProjectDeliverableResponse(UUID id, UUID projectId, String stageName, LocalDate dueDate,
                                         UUID rubricId, String status, int revision, UUID documentId,
                                         String fileName, String fileUrl, UUID submittedBy,
                                         Instant submittedAt, Instant evaluatedAt,
                                         DeliverableEvaluationResponse latestEvaluation) {
    public static ProjectDeliverableResponse from(DeliverableView view) {
        return new ProjectDeliverableResponse(view.id(), view.projectId(), view.stageName(), view.dueDate(),
                view.rubricId(), view.status().name(), view.revision(), view.documentId(), view.fileName(),
                view.fileUrl(), view.submittedBy(), view.submittedAt(), view.evaluatedAt(),
                view.latestEvaluation() == null ? null : DeliverableEvaluationResponse.from(view.latestEvaluation()));
    }
}
