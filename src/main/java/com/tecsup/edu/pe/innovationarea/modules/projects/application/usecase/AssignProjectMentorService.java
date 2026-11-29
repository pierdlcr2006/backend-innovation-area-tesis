package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort.MentorCandidate;
import java.util.List;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AssignProjectMentorCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AssignProjectMentorUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAssignmentNotificationPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAssignmentRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorAssignment;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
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
    private final MentorAssignmentRepositoryPort assignments;
    private final Clock clock;

    public AssignProjectMentorService(ProjectRepositoryPort projectRepository, UserLookupPort userLookup,
                                     ProjectAuditPort projectAudit, ProjectEventPublisherPort eventPublisher,
                                     MentorAssignmentNotificationPort notification,
                                     MentorAssignmentRepositoryPort assignments, Clock clock) {
        this.projectRepository = projectRepository;
        this.userLookup = userLookup;
        this.projectAudit = projectAudit;
        this.eventPublisher = eventPublisher;
        this.notification = notification;
        this.assignments = assignments;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentorCandidate> searchCandidates(java.util.UUID projectId, String search) {
        var project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
        return userLookup.searchActiveTeachers(search.strip()).stream()
                .filter(candidate -> !project.createdBy().value().equals(candidate.id()))
                .filter(candidate -> !project.hasActiveMember(new UserId(candidate.id()), ProjectMemberRole.MENTOR))
                .toList();
    }

    @Override
    @Transactional
    public MentorAssignment assignMentor(AssignProjectMentorCommand command) {
        ProjectUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        if (!userLookup.isActiveTeacher(command.mentorId())) {
            throw new BusinessException("MENTOR_NOT_TEACHER", "El mentor debe ser un docente activo");
        }
        var project = projectRepository.findById(command.projectId())
                .orElseThrow(() -> new ProjectNotFoundException(command.projectId()));
        if (project.createdBy().value().equals(command.mentorId())) {
            throw new BusinessException("MENTOR_IS_PROJECT_OWNER", "El creador del proyecto no puede ser su mentor");
        }
        if (project.hasActiveMember(new UserId(command.mentorId()), ProjectMemberRole.MENTOR)) {
            throw new BusinessException("MENTOR_ALREADY_ACTIVE", "El docente ya es mentor activo de este proyecto");
        }
        if (assignments.findPendingByProjectForUpdate(command.projectId()).isPresent()) {
            throw new BusinessException("MENTOR_ASSIGNMENT_PENDING", "El proyecto ya tiene una asignación de mentor pendiente");
        }
        var assignment = assignments.save(MentorAssignment.pending(command.projectId(), project.name(), command.mentorId(),
                command.actorId(), clock.instant()));
        project.recordMentorInvitation(new UserId(command.actorId()), clock.instant());
        projectRepository.save(project);
        projectAudit.recordProjectUpdated(project.id().value(), command.actorId());
        eventPublisher.publishProjectChanged(project.id().value(), "PROJECT_MENTOR_INVITED");
        notification.notifyMentor(project.id().value(), command.mentorId(), project.name());
        return assignment;
    }
}
