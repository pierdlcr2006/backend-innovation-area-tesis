package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UpdateProjectCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.UpdateProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.CampusLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.InnovationLineRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.InnovationLineNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class UpdateProjectService implements UpdateProjectUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final InnovationLineRepositoryPort innovationLineRepository;
    private final UserLookupPort userLookup;
    private final CampusLookupPort campusLookup;
    private final ProjectAuditPort projectAudit;
    private final ProjectEventPublisherPort eventPublisher;
    private final Clock clock;

    public UpdateProjectService(ProjectRepositoryPort projectRepository, InnovationLineRepositoryPort innovationLineRepository, UserLookupPort userLookup, CampusLookupPort campusLookup, ProjectAuditPort projectAudit, ProjectEventPublisherPort eventPublisher, Clock clock) {
        this.projectRepository = projectRepository;
        this.innovationLineRepository = innovationLineRepository;
        this.userLookup = userLookup;
        this.campusLookup = campusLookup;
        this.projectAudit = projectAudit;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectResult update(UpdateProjectCommand command) {
        ProjectUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        ProjectUseCaseSupport.ensureCampusExists(command.campusCode(), campusLookup);
        var innovationLine = innovationLineRepository.findActiveByCode(command.innovationLineCode())
                .orElseThrow(() -> new InnovationLineNotFoundException(command.innovationLineCode()));
        var project = projectRepository.findById(command.projectId())
                .orElseThrow(() -> new ProjectNotFoundException(command.projectId()));

        project.updateDetails(
                command.name(),
                command.description(),
                command.executiveSummary(),
                innovationLine.id(),
                ProjectUseCaseSupport.parseVisibility(command.visibility()),
                new CampusCode(command.campusCode()),
                new CareerCode(command.careerCode()),
                command.startDate(),
                command.endDate(),
                command.tags(),
                new UserId(command.actorId()),
                clock.instant()
        );

        var saved = projectRepository.save(project);
        projectAudit.recordProjectUpdated(saved.id().value(), command.actorId());
        eventPublisher.publishProjectChanged(saved.id().value(), "PROJECT_UPDATED");
        return ProjectApplicationMapper.toResult(saved);
    }
}
