package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectAccessDeniedException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectDocumentNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.InvalidProjectScheduleException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectMemberAlreadyExistsException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectMemberNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectStageNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.DocumentId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.InnovationLineId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectVersion;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class Project {

    private final ProjectId id;
    private String name;
    private String description;
    private String executiveSummary;
    private InnovationLineId innovationLineId;
    private ProjectStatus status;
    private ProjectVisibility visibility;
    private CampusCode campusCode;
    private CareerCode careerCode;
    private LocalDate startDate;
    private LocalDate endDate;
    private ProjectVersion version;
    private Set<String> tags;
    private boolean deleted;
    private final UserId createdBy;
    private UserId updatedBy;
    private final Instant createdAt;
    private Instant updatedAt;
    private final List<ProjectMember> members;
    private final List<ProjectStage> stages;
    private final List<ProjectDocument> documents;
    private final List<ProjectEvaluation> evaluations;
    private final List<ProjectComment> comments;
    private final List<ProjectTimelineEvent> timelineEvents;
    private final List<ProjectKpi> kpis;

    public Project(
            ProjectId id,
            String name,
            String description,
            String executiveSummary,
            InnovationLineId innovationLineId,
            ProjectStatus status,
            ProjectVisibility visibility,
            CampusCode campusCode,
            CareerCode careerCode,
            LocalDate startDate,
            LocalDate endDate,
            ProjectVersion version,
            Set<String> tags,
            boolean deleted,
            UserId createdBy,
            UserId updatedBy,
            Instant createdAt,
            Instant updatedAt,
            List<ProjectMember> members,
            List<ProjectStage> stages,
            List<ProjectDocument> documents,
            List<ProjectEvaluation> evaluations,
            List<ProjectComment> comments,
            List<ProjectTimelineEvent> timelineEvents,
            List<ProjectKpi> kpis
    ) {
        this.id = Objects.requireNonNull(id, "Project id is required");
        this.name = requireText(name, "Project name is required");
        this.description = requireText(description, "Project description is required");
        this.executiveSummary = blankToNull(executiveSummary);
        this.innovationLineId = Objects.requireNonNull(innovationLineId, "Innovation line is required");
        this.status = Objects.requireNonNull(status, "Project status is required");
        this.visibility = Objects.requireNonNull(visibility, "Project visibility is required");
        this.campusCode = Objects.requireNonNull(campusCode, "Campus code is required");
        this.careerCode = Objects.requireNonNull(careerCode, "Career code is required");
        validateProjectDateRange(startDate, endDate);
        this.startDate = startDate;
        this.endDate = endDate;
        this.version = Objects.requireNonNull(version, "Project version is required");
        this.tags = normalizeTags(tags);
        this.deleted = deleted;
        this.createdBy = Objects.requireNonNull(createdBy, "Project creator is required");
        this.updatedBy = Objects.requireNonNull(updatedBy, "Project updater is required");
        this.createdAt = Objects.requireNonNull(createdAt, "Created date is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Updated date is required");
        this.members = new ArrayList<>(Objects.requireNonNullElse(members, List.of()));
        this.stages = new ArrayList<>(Objects.requireNonNullElse(stages, List.of()));
        this.documents = new ArrayList<>(Objects.requireNonNullElse(documents, List.of()));
        this.evaluations = new ArrayList<>(Objects.requireNonNullElse(evaluations, List.of()));
        this.comments = new ArrayList<>(Objects.requireNonNullElse(comments, List.of()));
        this.timelineEvents = new ArrayList<>(Objects.requireNonNullElse(timelineEvents, List.of()));
        this.kpis = new ArrayList<>(Objects.requireNonNullElse(kpis, List.of()));
    }

    public static Project create(
            ProjectId id,
            String name,
            String description,
            String executiveSummary,
            InnovationLineId innovationLineId,
            ProjectVisibility visibility,
            CampusCode campusCode,
            CareerCode careerCode,
            LocalDate startDate,
            LocalDate endDate,
            Set<String> tags,
            UserId ownerId,
            Instant now
    ) {
        Project project = new Project(
                id,
                name,
                description,
                executiveSummary,
                innovationLineId,
                ProjectStatus.DRAFT,
                visibility,
                campusCode,
                careerCode,
                startDate,
                endDate,
                ProjectVersion.initial(),
                tags,
                false,
                ownerId,
                ownerId,
                now,
                now,
                List.of(ProjectMember.create(ownerId, ProjectMemberRole.OWNER, now)),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of()
        );
        project.addTimeline(ProjectTimelineEventType.PROJECT_CREATED, "Project created", ownerId, now);
        return project;
    }

    public void updateDetails(
            String name,
            String description,
            String executiveSummary,
            InnovationLineId innovationLineId,
            ProjectVisibility visibility,
            CampusCode campusCode,
            CareerCode careerCode,
            LocalDate startDate,
            LocalDate endDate,
            Set<String> tags,
            UserId actorId,
            Instant now
    ) {
        ensureNotDeleted();
        this.name = requireText(name, "Project name is required");
        this.description = requireText(description, "Project description is required");
        this.executiveSummary = blankToNull(executiveSummary);
        this.innovationLineId = Objects.requireNonNull(innovationLineId, "Innovation line is required");
        this.visibility = Objects.requireNonNull(visibility, "Project visibility is required");
        this.campusCode = Objects.requireNonNull(campusCode, "Campus code is required");
        this.careerCode = Objects.requireNonNull(careerCode, "Career code is required");
        validateProjectDateRange(startDate, endDate);
        validateExistingStagesWithinRange(startDate, endDate);
        this.startDate = startDate;
        this.endDate = endDate;
        this.tags = normalizeTags(tags);
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.PROJECT_UPDATED, "Project details updated", actorId, now);
    }

    public void changeStatus(ProjectStatus nextStatus, String reason, UserId actorId, Instant now) {
        ensureNotDeleted();
        ProjectStatus previousStatus = status;
        this.status = Objects.requireNonNull(nextStatus, "Next project status is required");
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.STATUS_CHANGED, "Project status changed from " + previousStatus + " to " + nextStatus + detail(reason), actorId, now);
    }

    public void markDeleted(UserId actorId, Instant now) {
        ensureNotDeleted();
        this.deleted = true;
        this.status = ProjectStatus.ARCHIVED;
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.DELETED, "Project logically deleted", actorId, now);
    }

    public void addMember(UserId userId, ProjectMemberRole role, UserId actorId, Instant now) {
        ensureNotDeleted();
        Objects.requireNonNull(userId, "Member user id is required");
        Objects.requireNonNull(role, "Project member role is required");
        if (members.stream().anyMatch(member -> member.active() && member.userId().equals(userId))) {
            throw new ProjectMemberAlreadyExistsException(userId.value());
        }
        members.add(ProjectMember.create(userId, role, now));
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.MEMBER_ADDED, "Project member added as " + role, actorId, now);
    }

    public void removeMember(UserId userId, UserId actorId, Instant now) {
        ensureNotDeleted();
        for (int index = 0; index < members.size(); index++) {
            ProjectMember member = members.get(index);
            if (member.active() && member.userId().equals(userId)) {
                members.set(index, member.deactivate(now));
                touch(actorId, now);
                addTimeline(ProjectTimelineEventType.MEMBER_REMOVED, "Project member removed", actorId, now);
                return;
            }
        }
        throw new ProjectMemberNotFoundException(userId.value());
    }

    public void assignMentor(UserId mentorId, UserId actorId, Instant now) {
        ensureNotDeleted();
        for (int index = 0; index < members.size(); index++) {
            ProjectMember member = members.get(index);
            if (member.active() && member.userId().equals(mentorId)) {
                if (member.role() == ProjectMemberRole.OWNER) {
                    throw new BusinessException("PROJECT_OWNER_CANNOT_BE_MENTOR", "Project owner cannot be reassigned as mentor");
                }
                members.set(index, member.withRole(ProjectMemberRole.MENTOR));
                touch(actorId, now);
                addTimeline(ProjectTimelineEventType.MENTOR_ASSIGNED, "Project mentor assigned", actorId, now);
                return;
            }
        }
        members.add(ProjectMember.create(mentorId, ProjectMemberRole.MENTOR, now));
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.MENTOR_ASSIGNED, "Project mentor assigned", actorId, now);
    }

    public void acceptMentor(UserId mentorId, Instant now) {
        ensureNotDeleted();
        for (int index = 0; index < members.size(); index++) {
            ProjectMember member = members.get(index);
            if (member.active() && member.role() == ProjectMemberRole.MENTOR && !member.userId().equals(mentorId)) {
                members.set(index, member.deactivate(now));
            }
        }
        assignMentor(mentorId, mentorId, now);
    }

    public void recordMentorInvitation(UserId actorId, Instant now) {
        ensureNotDeleted();
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.MENTOR_INVITED,
                "Se invitó a un docente para acompañar el proyecto como mentor", actorId, now);
    }

    public void recordMentorRejection(UserId mentorId, Instant now) {
        ensureNotDeleted();
        touch(mentorId, now);
        addTimeline(ProjectTimelineEventType.MENTOR_REJECTED,
                "El docente rechazó la invitación para ser mentor", mentorId, now);
    }

    public void addStage(String name, String description, LocalDate startDate, LocalDate endDate, int orderIndex, UserId actorId, Instant now) {
        ensureNotDeleted();
        validateStageWithinProjectRange(startDate, endDate);
        if (stages.stream().anyMatch(stage -> stage.orderIndex() == orderIndex)) {
            throw new BusinessException("PROJECT_STAGE_ORDER_DUPLICATED", "El índice del hito ya está ocupado en este proyecto");
        }
        stages.add(ProjectStage.create(name, description, startDate, endDate, orderIndex, actorId, now));
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.STAGE_ADDED, "Project stage added: " + name, actorId, now);
    }

    public void recordDeliverableSubmission(UUID stageId, UserId actorId, Instant now) {
        ensureNotDeleted();
        if (stages.stream().noneMatch(stage -> stage.id().equals(stageId))) {
            throw new ProjectStageNotFoundException(stageId);
        }
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.DELIVERABLE_SUBMITTED,
                "Entregable del hito enviado", actorId, now);
    }

    public void recordDeliverableEvaluation(UUID stageId, UserId actorId, Instant now) {
        ensureNotDeleted();
        if (!hasActiveMember(actorId, ProjectMemberRole.MENTOR)
                || stages.stream().noneMatch(stage -> stage.id().equals(stageId))) {
            throw new ProjectAccessDeniedException("Solo el mentor activo puede registrar la evaluación del hito");
        }
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.DELIVERABLE_EVALUATED,
                "Entregable del hito evaluado por el mentor", actorId, now);
    }

    public void completeStage(UUID stageId, UserId actorId, Instant now) {
        ensureNotDeleted();
        for (int index = 0; index < stages.size(); index++) {
            ProjectStage stage = stages.get(index);
            if (stage.id().equals(stageId)) {
                if (stage.completed()) {
                    throw new BusinessException("PROJECT_STAGE_ALREADY_COMPLETED", "El hito ya está completado");
                }
                stages.set(index, stage.complete(now));
                touch(actorId, now);
                addTimeline(ProjectTimelineEventType.STAGE_COMPLETED, "Project stage completed: " + stage.name(), actorId, now);
                return;
            }
        }
        throw new ProjectStageNotFoundException(stageId);
    }

    public void addDocument(String fileName, String fileUrl, String contentType, long size, ProjectDocumentType documentType, UserId actorId, Instant now) {
        ensureNotDeleted();
        documents.add(ProjectDocument.create(fileName, fileUrl, contentType, size, documentType, actorId, now));
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.DOCUMENT_UPLOADED, "Project document uploaded: " + fileName, actorId, now);
    }

    public ProjectDocument addMentorSessionMinutes(String fileName, String fileUrl, String contentType,
                                                    long size, UserId actorId, Instant now) {
        ensureNotDeleted();
        if (!hasActiveMember(actorId, ProjectMemberRole.MENTOR)) {
            throw new ProjectAccessDeniedException("Solo un mentor activo puede adjuntar el acta de asesoría");
        }
        ProjectDocument document = ProjectDocument.create(fileName, fileUrl, contentType, size,
                ProjectDocumentType.REPORT, actorId, now);
        documents.add(document);
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.DOCUMENT_UPLOADED, "Acta de asesoría cargada", actorId, now);
        return document;
    }

    public ProjectDocument removeDocument(DocumentId documentId, UserId actorId, Instant now) {
        ensureNotDeleted();
        ProjectDocument removed = documents.stream()
                .filter(document -> document.id().equals(documentId))
                .findFirst()
                .orElse(null);
        if (removed == null) {
            throw new ProjectDocumentNotFoundException(documentId.value());
        }
        documents.remove(removed);
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.DOCUMENT_REMOVED, "Project document removed", actorId, now);
        return removed;
    }

    public void addComment(String content, UserId actorId, Instant now) {
        ensureNotDeleted();
        comments.add(ProjectComment.create(actorId, content, now));
        addTimeline(ProjectTimelineEventType.COMMENT_ADDED, "Project comment added", actorId, now);
        updatedBy = actorId;
        updatedAt = now;
    }

    public void addMentorFeedback(String content, UserId actorId, Instant now) {
        ensureNotDeleted();
        if (!hasActiveMember(actorId, ProjectMemberRole.MENTOR)) {
            throw new ProjectAccessDeniedException(
                    "Solo un mentor activo del proyecto puede registrar feedback");
        }
        comments.add(ProjectComment.mentorFeedback(actorId, content, now));
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.COMMENT_ADDED, "Feedback del mentor registrado", actorId, now);
    }

    public ProjectComment addMentorStageFeedback(UUID stageId, String content, UserId actorId, Instant now) {
        ensureNotDeleted();
        if (!hasActiveMember(actorId, ProjectMemberRole.MENTOR)) {
            throw new BusinessException("MENTOR_FEEDBACK_FORBIDDEN", "Solo un mentor activo puede comentar un hito");
        }
        if (stages.stream().noneMatch(stage -> stage.id().equals(stageId))) {
            throw new ProjectStageNotFoundException(stageId);
        }
        ProjectComment feedback = ProjectComment.mentorStageFeedback(actorId, content, stageId, now);
        comments.add(feedback);
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.COMMENT_ADDED, "Feedback del mentor registrado en un hito", actorId, now);
        return feedback;
    }

    public ProjectDocument addFeedbackAttachment(UUID feedbackId, String fileName, String fileUrl,
                                                 String contentType, long size, UserId actorId, Instant now) {
        if (comments.stream().noneMatch(comment -> comment.id().equals(feedbackId)
                && comment.kind() == ProjectCommentKind.MENTOR_FEEDBACK && comment.deletedAt() == null
                && comment.authorId().equals(actorId))) {
            throw new BusinessException("MENTOR_FEEDBACK_FORBIDDEN", "El adjunto debe pertenecer a un feedback propio activo");
        }
        ProjectDocument document = ProjectDocument.feedbackAttachment(fileName, fileUrl, contentType,
                size, actorId, feedbackId, now);
        documents.add(document);
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.DOCUMENT_UPLOADED, "Adjunto del feedback de mentoría cargado", actorId, now);
        return document;
    }

    public ProjectComment editMentorFeedback(UUID feedbackId, String content, UserId actorId, Instant now) {
        int index = mentorFeedbackIndex(feedbackId, actorId);
        ProjectComment edited = comments.get(index).edit(content, now);
        comments.set(index, edited);
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.COMMENT_UPDATED, "Feedback del mentor editado", actorId, now);
        return edited;
    }

    public void deleteMentorFeedback(UUID feedbackId, UserId actorId, Instant now) {
        int index = mentorFeedbackIndex(feedbackId, actorId);
        comments.set(index, comments.get(index).delete(now));
        touch(actorId, now);
        addTimeline(ProjectTimelineEventType.COMMENT_REMOVED, "Feedback del mentor retirado", actorId, now);
    }

    private int mentorFeedbackIndex(UUID feedbackId, UserId actorId) {
        ensureNotDeleted();
        if (!hasActiveMember(actorId, ProjectMemberRole.MENTOR)) {
            throw new BusinessException("MENTOR_FEEDBACK_FORBIDDEN", "Solo un mentor activo puede gestionar su feedback");
        }
        for (int index = 0; index < comments.size(); index++) {
            ProjectComment comment = comments.get(index);
            if (comment.id().equals(feedbackId) && comment.kind() == ProjectCommentKind.MENTOR_FEEDBACK
                    && comment.deletedAt() == null) {
                if (!comment.authorId().equals(actorId)) {
                    throw new BusinessException("MENTOR_FEEDBACK_FORBIDDEN", "Solo el autor puede editar o retirar su feedback");
                }
                return index;
            }
        }
        throw new ResourceNotFoundException("MENTOR_FEEDBACK_NOT_FOUND", "No se encontró el feedback activo indicado");
    }

    public void addEvaluation(UserId reviewerId, BigDecimal score, String comments, Instant now) {
        ensureNotDeleted();
        evaluations.add(ProjectEvaluation.create(reviewerId, score, comments, now));
        touch(reviewerId, now);
        addTimeline(ProjectTimelineEventType.EVALUATED, "Project evaluated with score " + score, reviewerId, now);
    }

    public void addKpi(String code, String name, String value, UserId actorId, Instant measuredAt) {
        ensureNotDeleted();
        ProjectKpi kpi = ProjectKpi.create(code, name, value, measuredAt);
        kpis.add(kpi);
        touch(actorId, measuredAt);
        addTimeline(ProjectTimelineEventType.KPI_RECORDED, "Project KPI recorded: " + kpi.code(), actorId, measuredAt);
    }

    public boolean hasActiveMember(UserId userId, ProjectMemberRole role) {
        return members.stream().anyMatch(member -> member.active() && member.userId().equals(userId) && member.role() == role);
    }

    public ProjectId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public String executiveSummary() {
        return executiveSummary;
    }

    public InnovationLineId innovationLineId() {
        return innovationLineId;
    }

    public ProjectStatus status() {
        return status;
    }

    public ProjectVisibility visibility() {
        return visibility;
    }

    public CampusCode campusCode() {
        return campusCode;
    }

    public CareerCode careerCode() {
        return careerCode;
    }

    public LocalDate startDate() {
        return startDate;
    }

    public LocalDate endDate() {
        return endDate;
    }

    public ProjectVersion version() {
        return version;
    }

    public Set<String> tags() {
        return Collections.unmodifiableSet(tags);
    }

    public boolean deleted() {
        return deleted;
    }

    public UserId createdBy() {
        return createdBy;
    }

    public UserId updatedBy() {
        return updatedBy;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public List<ProjectMember> members() {
        return Collections.unmodifiableList(members);
    }

    public List<ProjectStage> stages() {
        return Collections.unmodifiableList(stages);
    }

    public List<ProjectDocument> documents() {
        return Collections.unmodifiableList(documents);
    }

    public List<ProjectEvaluation> evaluations() {
        return Collections.unmodifiableList(evaluations);
    }

    public List<ProjectComment> comments() {
        return Collections.unmodifiableList(comments);
    }

    public List<ProjectTimelineEvent> timelineEvents() {
        return Collections.unmodifiableList(timelineEvents);
    }

    public List<ProjectKpi> kpis() {
        return Collections.unmodifiableList(kpis);
    }

    private void touch(UserId actorId, Instant now) {
        updatedBy = Objects.requireNonNull(actorId, "Project updater is required");
        updatedAt = Objects.requireNonNull(now, "Updated date is required");
        version = version.next();
    }

    private void addTimeline(ProjectTimelineEventType type, String description, UserId actorId, Instant now) {
        timelineEvents.add(ProjectTimelineEvent.create(type, description, actorId, now));
    }

    private void ensureNotDeleted() {
        if (deleted) {
            throw new BusinessException("PROJECT_ALREADY_DELETED", "Deleted projects cannot be modified");
        }
    }

    private void validateStageWithinProjectRange(LocalDate stageStartDate, LocalDate stageEndDate) {
        if (stageStartDate != null && startDate != null && stageStartDate.isBefore(startDate)) {
            throw new InvalidProjectScheduleException("Project stage start date cannot be before project start date");
        }
        if (stageEndDate != null && endDate != null && stageEndDate.isAfter(endDate)) {
            throw new InvalidProjectScheduleException("Project stage end date cannot be after project end date");
        }
    }

    private void validateExistingStagesWithinRange(LocalDate nextStartDate, LocalDate nextEndDate) {
        for (ProjectStage stage : stages) {
            if (stage.startDate() != null && nextStartDate != null && stage.startDate().isBefore(nextStartDate)) {
                throw new InvalidProjectScheduleException("Existing project stages cannot be outside the project date range");
            }
            if (stage.endDate() != null && nextEndDate != null && stage.endDate().isAfter(nextEndDate)) {
                throw new InvalidProjectScheduleException("Existing project stages cannot be outside the project date range");
            }
        }
    }

    private static void validateProjectDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new InvalidProjectScheduleException("Project start date cannot be after end date");
        }
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static Set<String> normalizeTags(Set<String> tags) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String tag : Objects.requireNonNullElse(tags, Set.<String>of())) {
            if (tag != null && !tag.isBlank()) {
                normalized.add(tag.trim().toLowerCase());
            }
        }
        return normalized;
    }

    private static String detail(String reason) {
        return reason == null || reason.isBlank() ? "" : " (" + reason.trim() + ")";
    }
}
