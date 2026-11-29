package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.ChangeProjectStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ChangeProjectStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectAccessDeniedException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectStatus;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.service.ProjectLifecyclePolicy;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class ChangeProjectStatusService implements ChangeProjectStatusUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final UserLookupPort userLookup;
    private final ProjectAuditPort projectAudit;
    private final ProjectEventPublisherPort eventPublisher;
    private final ProjectLifecyclePolicy lifecyclePolicy = new ProjectLifecyclePolicy();
    private final Clock clock;

    public ChangeProjectStatusService(ProjectRepositoryPort projectRepository, UserLookupPort userLookup, ProjectAuditPort projectAudit, ProjectEventPublisherPort eventPublisher, Clock clock) {
        this.projectRepository = projectRepository;
        this.userLookup = userLookup;
        this.projectAudit = projectAudit;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectResult changeStatus(ChangeProjectStatusCommand command) {
        ProjectUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        var project = projectRepository.findById(command.projectId())
                .orElseThrow(() -> new ProjectNotFoundException(command.projectId()));
        var nextStatus = ProjectUseCaseSupport.parseStatus(command.status());
        if ((nextStatus == ProjectStatus.DRAFT || nextStatus == ProjectStatus.SUBMITTED)
                && !project.hasActiveMember(new UserId(command.actorId()), ProjectMemberRole.OWNER)) {
            throw new ProjectAccessDeniedException("Solo el propietario puede enviar o devolver su proyecto a borrador");
        }
        if (nextStatus == ProjectStatus.REJECTED && (command.reason() == null || command.reason().isBlank())) {
            throw new BusinessException("PROJECT_STATUS_REASON_REQUIRED", "Debe indicar el motivo del rechazo");
        }
        lifecyclePolicy.ensureTransitionAllowed(project.status(), nextStatus);
        project.changeStatus(nextStatus, command.reason(), new UserId(command.actorId()), clock.instant());

        var saved = projectRepository.save(project);
        projectAudit.recordProjectStatusChanged(saved.id().value(), saved.status().name(), command.actorId());
        eventPublisher.publishProjectChanged(saved.id().value(), "PROJECT_STATUS_CHANGED");
        return ProjectApplicationMapper.toResult(saved);
    }
}
