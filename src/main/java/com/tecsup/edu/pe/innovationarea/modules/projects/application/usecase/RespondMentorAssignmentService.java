package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.RespondMentorAssignmentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAssignmentRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorAssignment;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
public class RespondMentorAssignmentService implements RespondMentorAssignmentUseCase {
    private final MentorAssignmentRepositoryPort assignments;
    private final ProjectRepositoryPort projects;
    private final ProjectAuditPort audit;
    private final ProjectEventPublisherPort events;
    private final Clock clock;

    public RespondMentorAssignmentService(MentorAssignmentRepositoryPort assignments, ProjectRepositoryPort projects,
                                          ProjectAuditPort audit, ProjectEventPublisherPort events, Clock clock) {
        this.assignments = assignments;
        this.projects = projects;
        this.audit = audit;
        this.events = events;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentorAssignment> listMine(UUID mentorId) {
        return assignments.findByMentor(mentorId);
    }

    @Override
    @Transactional
    public MentorAssignment respond(UUID projectId, UUID mentorId, boolean accept) {
        var assignment = assignments.findPendingByProjectForUpdate(projectId)
                .orElseThrow(() -> new BusinessException("MENTOR_ASSIGNMENT_NOT_PENDING", "No hay una asignación de mentor pendiente para este proyecto"));
        var answered = assignment.respond(mentorId, accept, clock.instant());
        var project = projects.findById(projectId).orElseThrow(() -> new ProjectNotFoundException(projectId));
        if (accept) {
            project.acceptMentor(new UserId(mentorId), clock.instant());
            assignments.supersedeAccepted(projectId, answered.id());
        } else {
            project.recordMentorRejection(new UserId(mentorId), clock.instant());
        }
        projects.save(project);
        assignments.save(answered);
        audit.recordProjectUpdated(projectId, mentorId);
        events.publishProjectChanged(projectId, accept ? "PROJECT_MENTOR_ACCEPTED" : "PROJECT_MENTOR_REJECTED");
        return answered;
    }
}
