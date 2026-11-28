package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.DeliverableAiReview;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.DeliverableDocumentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectDeliverable;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeliverableDocumentService implements DeliverableDocumentUseCase {
    private final ProjectRepositoryPort projects;
    private final ProjectDeliverableRepositoryPort deliverables;
    private final ProjectDocumentStoragePort storage;
    private final ProjectRubricRepositoryPort rubrics;
    private final DeliverableReviewPort review;

    public DeliverableDocumentService(ProjectRepositoryPort projects, ProjectDeliverableRepositoryPort deliverables,
            ProjectDocumentStoragePort storage, ProjectRubricRepositoryPort rubrics, DeliverableReviewPort review) {
        this.projects = projects;
        this.deliverables = deliverables;
        this.storage = storage;
        this.rubrics = rubrics;
        this.review = review;
    }

    @Override
    public File download(UUID projectId, UUID deliverableId, UUID documentId) {
        return load(projectId, deliverableId, documentId, false).file();
    }

    @Override
    public DeliverableAiReview review(UUID projectId, UUID deliverableId, UUID documentId) {
        var source = load(projectId, deliverableId, documentId, true);
        var rubric = rubrics.findById(ManageDeliverablesService.DEFAULT_RUBRIC_ID)
                .orElseThrow(() -> new ResourceNotFoundException("RUBRIC_NOT_FOUND", "No se encontró la rúbrica"));
        return review.review(source.file(), source.stageName(), rubric);
    }

    private Source load(UUID projectId, UUID deliverableId, UUID documentId, boolean forReview) {
        var deliverable = deliverables.findById(deliverableId)
                .filter(item -> projectId.equals(item.projectId()) && documentId.equals(item.documentId()))
                .filter(item -> !forReview || item.status() == ProjectDeliverable.Status.SUBMITTED)
                .orElseThrow(DeliverableDocumentService::unavailable);
        var project = projects.findById(projectId).filter(item -> !item.deleted())
                .orElseThrow(DeliverableDocumentService::unavailable);
        var stage = project.stages().stream().filter(item -> deliverableId.equals(item.id())).findFirst()
                .orElseThrow(DeliverableDocumentService::unavailable);
        var document = project.documents().stream().filter(item -> deliverable.documentId().equals(item.id().value()))
                .findFirst().orElseThrow(DeliverableDocumentService::unavailable);
        byte[] content = storage.read(projectId, document.fileName());
        return new Source(new File(document.fileName(), document.contentType(), content), stage.name());
    }

    private static ResourceNotFoundException unavailable() {
        return new ResourceNotFoundException("DELIVERABLE_FILE_UNAVAILABLE", "La revisión del archivo ya no está disponible");
    }

    private record Source(File file, String stageName) { }
}
