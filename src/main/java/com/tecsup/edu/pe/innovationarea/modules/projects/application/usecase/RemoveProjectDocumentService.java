package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.RemoveProjectDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.RemoveProjectDocumentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStorageDeleteRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDeliverableRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectDocument;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.DocumentId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Clock;
import java.util.UUID;

@Service
public class RemoveProjectDocumentService implements RemoveProjectDocumentUseCase {

    private static final Logger log = LoggerFactory.getLogger(RemoveProjectDocumentService.class);

    private final ProjectRepositoryPort projectRepository;
    private final ProjectDeliverableRepositoryPort deliverables;
    private final ProjectDocumentStoragePort documentStorage;
    private final UserLookupPort userLookup;
    private final ProjectAuditPort projectAudit;
    private final ProjectEventPublisherPort eventPublisher;
    private final Clock clock;

    public RemoveProjectDocumentService(ProjectRepositoryPort projectRepository, ProjectDeliverableRepositoryPort deliverables,
                                        ProjectDocumentStoragePort documentStorage, UserLookupPort userLookup,
                                        ProjectAuditPort projectAudit, ProjectEventPublisherPort eventPublisher, Clock clock) {
        this.projectRepository = projectRepository;
        this.deliverables = deliverables;
        this.documentStorage = documentStorage;
        this.userLookup = userLookup;
        this.projectAudit = projectAudit;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectResult removeDocument(RemoveProjectDocumentCommand command) {
        ProjectUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        deliverables.lockProject(command.projectId());
        var project = projectRepository.findById(command.projectId())
                .orElseThrow(() -> new ProjectNotFoundException(command.projectId()));
        if (project.documents().stream().anyMatch(document -> document.id().value().equals(command.documentId()))
                && deliverables.documentInUse(command.documentId())) {
            throw new BusinessException("DELIVERABLE_DOCUMENT_IN_USE",
                    "No se puede eliminar un documento vinculado a un entregable");
        }
        var removedDocument = project.removeDocument(new DocumentId(command.documentId()), new UserId(command.actorId()), clock.instant());
        var saved = projectRepository.save(project);
        registerDocumentStorageCleanup(saved.id().value(), removedDocument);
        projectAudit.recordProjectUpdated(saved.id().value(), command.actorId());
        eventPublisher.publishProjectChanged(saved.id().value(), "PROJECT_DOCUMENT_REMOVED");
        return ProjectApplicationMapper.toResult(saved);
    }

    private void registerDocumentStorageCleanup(UUID projectId, ProjectDocument document) {
        var request = new ProjectDocumentStorageDeleteRequest(projectId, document.fileName(), document.fileUrl());
        Runnable cleanup = () -> {
            try {
                documentStorage.delete(request);
            } catch (RuntimeException exception) {
                log.warn("Project document storage cleanup failed. projectId={}, documentId={}, fileName={}",
                        projectId,
                        document.id().value(),
                        document.fileName(),
                        exception);
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    cleanup.run();
                }
            });
            return;
        }
        cleanup.run();
    }
}
