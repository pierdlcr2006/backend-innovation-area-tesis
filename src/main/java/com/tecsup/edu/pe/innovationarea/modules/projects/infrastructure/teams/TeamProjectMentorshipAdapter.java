package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.teams;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAssignmentRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamProjectMentorshipPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.UUID;

@Component
public class TeamProjectMentorshipAdapter implements TeamProjectMentorshipPort {
    private final ProjectRepositoryPort projects;
    private final UserLookupPort users;
    private final MentorAssignmentRepositoryPort assignments;
    private final ProjectAuditPort audit;
    private final ProjectEventPublisherPort events;
    private final Clock clock;

    public TeamProjectMentorshipAdapter(ProjectRepositoryPort projects, UserLookupPort users,
                                        MentorAssignmentRepositoryPort assignments, ProjectAuditPort audit,
                                        ProjectEventPublisherPort events, Clock clock) {
        this.projects = projects;
        this.users = users;
        this.assignments = assignments;
        this.audit = audit;
        this.events = events;
        this.clock = clock;
    }

    @Override
    public void acceptMentor(UUID projectId, UUID mentorId) {
        if (!users.isActiveTeacher(mentorId)) {
            throw new BusinessException("MENTOR_NOT_TEACHER", "El mentor debe ser un docente activo");
        }
        // The project-row lock serializes this path with direct mentor assignments.
        assignments.findPendingByProjectForUpdate(projectId);
        var project = projects.findById(projectId).orElseThrow(() -> new ProjectNotFoundException(projectId));
        if (project.createdBy().value().equals(mentorId)) {
            throw new BusinessException("MENTOR_IS_PROJECT_OWNER", "El creador del proyecto no puede ser su mentor");
        }
        project.acceptMentor(new UserId(mentorId), clock.instant());
        projects.save(project);
        assignments.supersedeOpen(projectId);
        audit.recordProjectUpdated(projectId, mentorId);
        events.publishProjectChanged(projectId, "PROJECT_MENTOR_ACCEPTED");
    }
}
