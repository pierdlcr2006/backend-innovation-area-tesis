package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.RespondMentorAssignmentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAssignmentRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorAssignment;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorAssignmentProjectResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;

import java.text.Normalizer;
import java.time.Clock;
import java.util.Comparator;
import java.util.Locale;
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
    @Transactional(readOnly = true)
    public PagedResult<MentorAssignment> pageMine(UUID mentorId, String query, MentorAssignment.Status status,
                                                  UUID assignmentId, int page, int size) {
        if (page < 0 || size < 1 || size > 50 || (query != null && query.length() > 120)) {
            throw new BusinessException("MENTOR_ASSIGNMENT_FILTER_INVALID",
                    "Usa una página no negativa, entre 1 y 50 resultados y hasta 120 caracteres");
        }
        String term = query == null ? "" : searchable(query.strip());
        var matches = assignments.findByMentor(mentorId).stream()
                .filter(item -> assignmentId == null || assignmentId.equals(item.id()))
                .filter(item -> status == null || status == item.status())
                .filter(item -> term.isEmpty() || searchable(item.projectName()).contains(term))
                .sorted(Comparator.comparing((MentorAssignment item) -> item.status() != MentorAssignment.Status.PENDING)
                        .thenComparing(MentorAssignment::assignedAt, Comparator.reverseOrder())
                        .thenComparing(MentorAssignment::id))
                .toList();
        int totalPages = Math.ceilDiv(matches.size(), size);
        int current = Math.min(page, Math.max(0, totalPages - 1));
        int start = current * size;
        int end = start + Math.min(size, matches.size() - start);
        return new PagedResult<>(matches.subList(start, end), current, size, matches.size(), totalPages,
                current == 0, current >= totalPages - 1);
    }

    @Override
    @Transactional(readOnly = true)
    public MentorAssignmentProjectResult projectDetail(UUID mentorId, UUID assignmentId) {
        var assignment = assignments.findByMentor(mentorId).stream()
                .filter(item -> item.id().equals(assignmentId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("MENTOR_ASSIGNMENT_NOT_FOUND",
                        "El detalle del proyecto no está disponible para esta invitación."));
        var project = projects.findById(assignment.projectId()).filter(item -> !item.deleted())
                .orElseThrow(() -> new ProjectNotFoundException(assignment.projectId()));
        return new MentorAssignmentProjectResult(assignment.projectId(), project.executiveSummary());
    }

    private static String searchable(String value) {
        return Normalizer.normalize(value.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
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
        if (!answered.assignedBy().equals(mentorId)) {
            events.mentorResponded(projectId, answered.assignedBy(), project.name(), accept);
        }
        return answered;
    }
}
