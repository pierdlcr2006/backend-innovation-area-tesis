package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.EvaluateDeliverableCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ManageDeliverablesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ManageDeliverablesService implements ManageDeliverablesUseCase {
    public static final UUID DEFAULT_RUBRIC_ID = UUID.fromString("60000000-0000-0000-0000-000000000001");
    private final ProjectRepositoryPort projects;
    private final ProjectDeliverableRepositoryPort deliverables;
    private final ProjectRubricRepositoryPort rubrics;
    private final ProjectFeedbackRecipientPort teams;
    private final DeliverableNotificationPort notifications;
    private final ProjectAuditPort audit;
    private final Clock clock;

    public ManageDeliverablesService(ProjectRepositoryPort projects, ProjectDeliverableRepositoryPort deliverables,
                                     ProjectRubricRepositoryPort rubrics, ProjectFeedbackRecipientPort teams,
                                     DeliverableNotificationPort notifications, ProjectAuditPort audit, Clock clock) {
        this.projects = projects;
        this.deliverables = deliverables;
        this.rubrics = rubrics;
        this.teams = teams;
        this.notifications = notifications;
        this.audit = audit;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeliverableView> list(UUID projectId, String query, ProjectDeliverable.Status status) {
        Project project = project(projectId);
        String search = query == null ? "" : searchable(query.strip());
        Map<UUID, ProjectDeliverable> saved = deliverables.findByProject(projectId).stream()
                .collect(Collectors.toMap(ProjectDeliverable::id, item -> item));
        Map<UUID, DeliverableEvaluation> latest = deliverables.findLatestEvaluationsByProject(projectId);
        return project.stages().stream().sorted(Comparator.comparingInt(ProjectStage::orderIndex).thenComparing(ProjectStage::id))
                .map(stage -> view(project, stage, saved.getOrDefault(stage.id(),
                        ProjectDeliverable.pending(stage.id(), projectId)), latest.get(stage.id())))
                .filter(item -> status == null || item.status() == status)
                .filter(item -> search.isEmpty() || searchable(item.stageName()).contains(search)
                        || (item.fileName() != null && searchable(item.fileName()).contains(search)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<DeliverableView> listPage(UUID projectId, String query, ProjectDeliverable.Status status,
                                                int page, int size, UUID containing) {
        if (page < 0 || size < 1 || size > 50) {
            throw new BusinessException("DELIVERABLE_PAGE_INVALID", "La página debe ser no negativa y el tamaño debe estar entre 1 y 50");
        }
        List<DeliverableView> matches = list(projectId, query, status);
        int totalPages = Math.ceilDiv(matches.size(), size);
        int currentPage = Math.min(page, Math.max(0, totalPages - 1));
        if (containing != null) {
            for (int index = 0; index < matches.size(); index++) {
                if (matches.get(index).id().equals(containing)) {
                    currentPage = index / size;
                    break;
                }
            }
        }
        int start = currentPage * size;
        int end = start + Math.min(size, matches.size() - start);
        return new PagedResult<>(matches.subList(start, end), currentPage, size, matches.size(), totalPages,
                currentPage == 0, currentPage >= totalPages - 1);
    }

    private static String searchable(String text) {
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
    }

    @Override
    @Transactional
    public DeliverableView submit(UUID projectId, UUID deliverableId, UUID documentId, UUID actorId) {
        deliverables.lockProject(projectId);
        Project project = project(projectId);
        if (project.status() == ProjectStatus.ARCHIVED || project.status() == ProjectStatus.COMPLETED
                || project.status() == ProjectStatus.REJECTED) {
            throw new BusinessException("DELIVERABLE_PROJECT_CLOSED", "El proyecto no admite nuevas entregas");
        }
        boolean participant = project.members().stream().anyMatch(member -> member.active()
                && member.userId().value().equals(actorId)
                && (member.role() == ProjectMemberRole.OWNER || member.role() == ProjectMemberRole.MEMBER));
        if (!participant) {
            participant = teams.activeLinkedTeamMemberIds(projectId).contains(actorId);
        }
        if (!participant) {
            throw new BusinessException("DELIVERABLE_SUBMIT_FORBIDDEN", "Solo un integrante activo puede enviar el entregable");
        }
        ProjectStage stage = stage(project, deliverableId);
        if (stage.completed()) {
            throw new BusinessException("DELIVERABLE_STAGE_COMPLETED", "El hito completado no admite nuevos envíos");
        }
        if (project.documents().stream().noneMatch(document -> document.id().value().equals(documentId))) {
            throw new BusinessException("DELIVERABLE_DOCUMENT_INVALID", "El documento debe estar registrado en este proyecto");
        }
        ProjectDeliverable current = deliverables.findById(deliverableId)
                .orElseGet(() -> ProjectDeliverable.pending(deliverableId, projectId));
        Instant now = clock.instant();
        ProjectDeliverable submitted = current.submit(documentId, actorId, now);
        deliverables.save(submitted);
        project.recordDeliverableSubmission(stage.id(), new UserId(actorId), now);
        projects.save(project);
        audit.recordProjectUpdated(projectId, actorId);
        Set<UUID> mentors = project.members().stream().filter(member -> member.active()
                && member.role() == ProjectMemberRole.MENTOR)
                .map(member -> member.userId().value()).collect(Collectors.toSet());
        notifications.submitted(projectId, deliverableId, project.name(), mentors);
        return view(project, stage, submitted, deliverables.findLatestEvaluationsByProject(projectId).get(deliverableId));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectRubric rubric(UUID rubricId) {
        return rubrics.findById(rubricId)
                .orElseThrow(() -> new ResourceNotFoundException("RUBRIC_NOT_FOUND", "No se encontró la rúbrica"));
    }

    @Override
    @Transactional
    public DeliverableEvaluation evaluate(EvaluateDeliverableCommand command) {
        deliverables.lockProject(command.projectId());
        Project project = project(command.projectId());
        if (!project.hasActiveMember(new UserId(command.mentorId()), ProjectMemberRole.MENTOR)) {
            throw new BusinessException("DELIVERABLE_EVALUATE_FORBIDDEN", "Solo el mentor activo puede evaluar esta entrega");
        }
        stage(project, command.deliverableId());
        ProjectDeliverable current = deliverables.findById(command.deliverableId())
                .orElseThrow(() -> new ResourceNotFoundException("DELIVERABLE_NOT_FOUND", "El entregable aún no fue enviado"));
        if (!current.projectId().equals(command.projectId())) {
            throw new ResourceNotFoundException("DELIVERABLE_NOT_FOUND", "No se encontró el entregable en este proyecto");
        }
        if (!DEFAULT_RUBRIC_ID.equals(command.rubricId())) {
            throw new BusinessException("DELIVERABLE_RUBRIC_INVALID", "La entrega requiere la rúbrica general vigente");
        }
        ProjectRubric rubric = rubric(command.rubricId());
        var total = rubric.total(command.scores());
        if (command.generalComment() == null || command.generalComment().isBlank()
                || command.generalComment().length() > 2000) {
            throw new BusinessException("DELIVERABLE_COMMENT_INVALID", "El comentario general debe tener entre 1 y 2000 caracteres");
        }
        Instant now = clock.instant();
        ProjectDeliverable reviewed = current.evaluate(command.decision(), now);
        DeliverableEvaluation evaluation = new DeliverableEvaluation(UUID.randomUUID(), command.deliverableId(),
                command.projectId(), current.documentId(), current.revision(), command.mentorId(), rubric.id(), total,
                command.generalComment().trim(), command.decision(), command.scores(), now);
        deliverables.save(reviewed);
        deliverables.saveEvaluation(evaluation);
        project.recordDeliverableEvaluation(command.deliverableId(), new UserId(command.mentorId()), now);
        projects.save(project);
        audit.recordProjectUpdated(command.projectId(), command.mentorId());
        Set<UUID> participants = new LinkedHashSet<>();
        project.members().stream().filter(member -> member.active()
                && (member.role() == ProjectMemberRole.OWNER || member.role() == ProjectMemberRole.MEMBER))
                .map(member -> member.userId().value()).forEach(participants::add);
        participants.addAll(teams.activeLinkedTeamMemberIds(command.projectId()));
        participants.remove(command.mentorId());
        notifications.evaluated(command.projectId(), command.deliverableId(), project.name(), participants);
        return evaluation;
    }

    @Override
    @Transactional(readOnly = true)
    public DeliverableEvaluationPage myEvaluations(UUID mentorId, UUID projectId, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException("DELIVERABLE_PAGE_INVALID", "La página debe ser no negativa y el tamaño estar entre 1 y 100");
        }
        return deliverables.findEvaluationsByMentor(mentorId, projectId, page, size);
    }

    private Project project(UUID id) {
        return projects.findById(id).filter(project -> !project.deleted())
                .orElseThrow(() -> new ProjectNotFoundException(id));
    }

    private ProjectStage stage(Project project, UUID stageId) {
        return project.stages().stream().filter(stage -> stage.id().equals(stageId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("DELIVERABLE_NOT_FOUND", "No existe un hito para este entregable"));
    }

    private DeliverableView view(Project project, ProjectStage stage, ProjectDeliverable deliverable,
                                 DeliverableEvaluation latestEvaluation) {
        ProjectDocument document = project.documents().stream()
                .filter(item -> item.id().value().equals(deliverable.documentId())).findFirst().orElse(null);
        return new DeliverableView(stage.id(), project.id().value(), stage.name(), stage.endDate(),
                DEFAULT_RUBRIC_ID, deliverable.status(), deliverable.revision(), deliverable.documentId(),
                document == null ? null : document.fileName(), document == null ? null : document.fileUrl(),
                deliverable.submittedBy(), deliverable.submittedAt(), deliverable.evaluatedAt(), latestEvaluation);
    }
}
