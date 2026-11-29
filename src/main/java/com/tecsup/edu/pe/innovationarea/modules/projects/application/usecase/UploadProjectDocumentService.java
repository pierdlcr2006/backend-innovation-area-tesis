package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UploadProjectDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.UploadProjectDocumentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectDocumentStorageRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.service.ProjectDocumentPolicy;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class UploadProjectDocumentService implements UploadProjectDocumentUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final ProjectDocumentStoragePort documentStorage;
    private final UserLookupPort userLookup;
    private final ProjectAuditPort projectAudit;
    private final ProjectEventPublisherPort eventPublisher;
    private final Clock clock;

    public UploadProjectDocumentService(ProjectRepositoryPort projectRepository, ProjectDocumentStoragePort documentStorage, UserLookupPort userLookup, ProjectAuditPort projectAudit, ProjectEventPublisherPort eventPublisher, Clock clock) {
        this.projectRepository = projectRepository;
        this.documentStorage = documentStorage;
        this.userLookup = userLookup;
        this.projectAudit = projectAudit;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectResult uploadDocument(UploadProjectDocumentCommand command) {
        ProjectUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        if (command.content() == null) {
            throw new BusinessException("PROJECT_EMPTY_DOCUMENT", "Project document file is required");
        }
        ProjectDocumentPolicy.validate(command.fileName(), command.contentType(), command.size());
        var project = projectRepository.findById(command.projectId())
                .orElseThrow(() -> new ProjectNotFoundException(command.projectId()));

        var stored = documentStorage.store(new ProjectDocumentStorageRequest(
                command.projectId(),
                command.fileName(),
                command.contentType(),
                command.size(),
                command.content()
        ));

        project.addDocument(
                stored.fileName(),
                stored.fileUrl(),
                stored.contentType(),
                stored.size(),
                ProjectUseCaseSupport.parseDocumentType(command.documentType()),
                new UserId(command.actorId()),
                clock.instant()
        );

        var saved = projectRepository.save(project);
        projectAudit.recordProjectUpdated(saved.id().value(), command.actorId());
        eventPublisher.publishProjectChanged(saved.id().value(), "PROJECT_DOCUMENT_UPLOADED");
        return ProjectApplicationMapper.toResult(saved);
    }
}
