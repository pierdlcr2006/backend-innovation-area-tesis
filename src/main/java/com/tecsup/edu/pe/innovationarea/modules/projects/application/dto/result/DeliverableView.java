package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectDeliverable;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.DeliverableEvaluation;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record DeliverableView(UUID id, UUID projectId, String stageName, LocalDate dueDate,
                              UUID rubricId, ProjectDeliverable.Status status, int revision,
                              UUID documentId, String fileName, String fileUrl,
                              UUID submittedBy, Instant submittedAt, Instant evaluatedAt,
                              DeliverableEvaluation latestEvaluation) {
}
