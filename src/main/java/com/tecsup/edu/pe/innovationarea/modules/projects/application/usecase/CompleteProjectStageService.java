package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.CompleteProjectStageCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.CompleteProjectStageUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class CompleteProjectStageService implements CompleteProjectStageUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final UserLookupPort userLookup;
    private final ProjectAuditPort projectAudit;
    private final ProjectEventPublisherPort eventPublisher;
    private final Clock clock;

    public CompleteProjectStageService(ProjectRepositoryPort projectRepository, UserLookupPort userLookup, ProjectAuditPort projectAudit, ProjectEventPublisherPort eventPublisher, Clock clock) {
        this.projectRepository = projectRepository;
        this.userLookup = userLookup;
        this.projectAudit = projectAudit;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectResult completeStage(CompleteProjectStageCommand command) {
        ProjectUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        var project = projectRepository.findById(command.projectId())
                .orElseThrow(() -> new ProjectNotFoundException(command.projectId()));
        project.completeStage(command.stageId(), new UserId(command.actorId()), clock.instant());
        var saved = projectRepository.save(project);
        projectAudit.recordProjectUpdated(saved.id().value(), command.actorId());
        eventPublisher.publishProjectChanged(saved.id().value(), "PROJECT_STAGE_COMPLETED");
        return ProjectApplicationMapper.toResult(saved);
    }
}
