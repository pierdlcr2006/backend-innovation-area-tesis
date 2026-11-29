package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import java.time.Instant;
import java.util.UUID;

public record ProjectDeliverable(UUID id, UUID projectId, UUID documentId, Status status,
                                 UUID submittedBy, Instant submittedAt, Instant evaluatedAt,
                                 int revision, Instant updatedAt) {
    public enum Status { PENDING, SUBMITTED, APPROVED, CHANGES_REQUESTED }

    public static ProjectDeliverable pending(UUID stageId, UUID projectId) {
        return new ProjectDeliverable(stageId, projectId, null, Status.PENDING, null, null, null, 0, null);
    }

    public ProjectDeliverable submit(UUID documentId, UUID userId, Instant now) {
        if (status != Status.PENDING && status != Status.CHANGES_REQUESTED) {
            throw new BusinessException("DELIVERABLE_NOT_SUBMITTABLE",
                    "Solo se puede enviar un entregable pendiente o con cambios solicitados");
        }
        if (documentId == null) {
            throw new BusinessException("DELIVERABLE_DOCUMENT_REQUIRED", "Seleccione un documento del proyecto");
        }
        return new ProjectDeliverable(id, projectId, documentId, Status.SUBMITTED, userId, now,
                null, revision + 1, now);
    }

    public ProjectDeliverable evaluate(Status decision, Instant now) {
        if (status != Status.SUBMITTED) {
            throw new BusinessException("DELIVERABLE_NOT_EVALUABLE", "Solo se puede evaluar un entregable enviado");
        }
        if (decision != Status.APPROVED && decision != Status.CHANGES_REQUESTED) {
            throw new BusinessException("DELIVERABLE_DECISION_INVALID", "La decisión debe aprobar o solicitar cambios");
        }
        return new ProjectDeliverable(id, projectId, documentId, decision, submittedBy, submittedAt,
                now, revision, now);
    }
}
