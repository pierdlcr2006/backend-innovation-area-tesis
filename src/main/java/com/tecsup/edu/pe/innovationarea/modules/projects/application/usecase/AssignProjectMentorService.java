package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AssignProjectMentorCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AssignProjectMentorUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAssignmentNotificationPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class AssignProjectMentorService implements AssignProjectMentorUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final UserLookupPort userLookup;
    private final ProjectAuditPort projectAudit;
    private final ProjectEventPublisherPort eventPublisher;
    private final MentorAssignmentNotificationPort notification;
    private final Clock clock;

    public AssignProjectMentorService(ProjectRepositoryPort projectRepository, UserLookupPort userLookup,
                                     ProjectAuditPort projectAudit, ProjectEventPublisherPort eventPublisher,
                                     MentorAssignmentNotificationPort notification, Clock clock) {
        this.projectRepository = projectRepository;
        this.userLookup = userLookup;
        this.projectAudit = projectAudit;
        this.eventPublisher = eventPublisher;
        this.notification = notification;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectResult assignMentor(AssignProjectMentorCommand command) {
        ProjectUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        ProjectUseCaseSupport.ensureUserExists(command.mentorId(), userLookup);
        var project = projectRepository.findById(command.projectId())
                .orElseThrow(() -> new ProjectNotFoundException(command.projectId()));
        project.assignMentor(new UserId(command.mentorId()), new UserId(command.actorId()), clock.instant());
        var saved = projectRepository.save(project);
        projectAudit.recordProjectUpdated(saved.id().value(), command.actorId());
        eventPublisher.publishProjectChanged(saved.id().value(), "PROJECT_MENTOR_ASSIGNED");
        notification.notifyMentor(saved.id().value(), command.mentorId(), saved.name());
        return ProjectApplicationMapper.toResult(saved);
    }
}
