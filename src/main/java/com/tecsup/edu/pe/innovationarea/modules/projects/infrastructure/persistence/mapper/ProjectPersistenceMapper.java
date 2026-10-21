package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.mapper;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectComment;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectDocument;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectEvaluation;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectKpi;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMember;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectStage;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectTimelineEvent;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.DocumentId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.InnovationLineId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectVersion;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.InnovationLineJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.ProjectCommentJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.ProjectDocumentJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.ProjectEvaluationJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.ProjectJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.ProjectKpiJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.ProjectMemberJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.ProjectStageJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.ProjectTimelineEventJpaEntity;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

public final class ProjectPersistenceMapper {

    private ProjectPersistenceMapper() {
    }

    public static Project toDomain(ProjectJpaEntity entity) {
        return new Project(
                new ProjectId(entity.getId()),
                entity.getName(),
                entity.getDescription(),
                entity.getExecutiveSummary(),
                new InnovationLineId(entity.getInnovationLine().getId()),
                entity.getStatus(),
                entity.getVisibility(),
                new CampusCode(entity.getCampusCode()),
                new CareerCode(entity.getCareerCode()),
                entity.getStartDate(),
                entity.getEndDate(),
                new ProjectVersion(entity.getVersion()),
                tagsToSet(entity.getTags()),
                entity.isDeleted(),
                new UserId(entity.getCreatedBy()),
                new UserId(entity.getUpdatedBy()),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getMembers().stream().map(ProjectPersistenceMapper::toDomain).toList(),
                entity.getStages().stream().map(ProjectPersistenceMapper::toDomain).toList(),
                entity.getDocuments().stream().map(ProjectPersistenceMapper::toDomain).toList(),
                entity.getEvaluations().stream().map(ProjectPersistenceMapper::toDomain).toList(),
                entity.getComments().stream().map(ProjectPersistenceMapper::toDomain).toList(),
                entity.getTimelineEvents().stream().map(ProjectPersistenceMapper::toDomain).toList(),
                entity.getKpis().stream().map(ProjectPersistenceMapper::toDomain).toList()
        );
    }

    public static ProjectJpaEntity toEntity(Project project) {
        ProjectJpaEntity entity = new ProjectJpaEntity();
        entity.setId(project.id().value());
        entity.setName(project.name());
        entity.setDescription(project.description());
        entity.setExecutiveSummary(project.executiveSummary());
        InnovationLineJpaEntity innovationLine = new InnovationLineJpaEntity();
        innovationLine.setId(project.innovationLineId().value());
        entity.setInnovationLine(innovationLine);
        entity.setStatus(project.status());
        entity.setVisibility(project.visibility());
        entity.setCampusCode(project.campusCode().value());
        entity.setCareerCode(project.careerCode().value());
        entity.setStartDate(project.startDate());
        entity.setEndDate(project.endDate());
        entity.setVersion(project.version().value());
        entity.setTags(setToTags(project.tags()));
        entity.setDeleted(project.deleted());
        entity.setCreatedBy(project.createdBy().value());
        entity.setUpdatedBy(project.updatedBy().value());
        entity.setCreatedAt(project.createdAt());
        entity.setUpdatedAt(project.updatedAt());

        entity.setMembers(project.members().stream().map(member -> toEntity(member, entity)).collect(Collectors.toCollection(LinkedHashSet::new)));
        entity.setStages(project.stages().stream().map(stage -> toEntity(stage, entity)).collect(Collectors.toCollection(LinkedHashSet::new)));
        entity.setDocuments(project.documents().stream().map(document -> toEntity(document, entity)).collect(Collectors.toCollection(LinkedHashSet::new)));
        entity.setEvaluations(project.evaluations().stream().map(evaluation -> toEntity(evaluation, entity)).collect(Collectors.toCollection(LinkedHashSet::new)));
        entity.setComments(project.comments().stream().map(comment -> toEntity(comment, entity)).collect(Collectors.toCollection(LinkedHashSet::new)));
        entity.setTimelineEvents(project.timelineEvents().stream().map(event -> toEntity(event, entity)).collect(Collectors.toCollection(LinkedHashSet::new)));
        entity.setKpis(project.kpis().stream().map(kpi -> toEntity(kpi, entity)).collect(Collectors.toCollection(LinkedHashSet::new)));
        return entity;
    }

    private static ProjectMember toDomain(ProjectMemberJpaEntity entity) {
        return new ProjectMember(entity.getId(), new UserId(entity.getUserId()), entity.getRole(), entity.isActive(), entity.getJoinedAt(), entity.getRemovedAt());
    }

    private static ProjectDocument toDomain(ProjectDocumentJpaEntity entity) {
        return new ProjectDocument(new DocumentId(entity.getId()), entity.getFileName(), entity.getFileUrl(),
                entity.getContentType(), entity.getSize(), entity.getDocumentType(), new UserId(entity.getUploadedBy()),
                entity.getUploadedAt(), entity.getFeedbackId());
    }

    private static ProjectStage toDomain(ProjectStageJpaEntity entity) {
        return new ProjectStage(entity.getId(), entity.getName(), entity.getDescription(), entity.getStartDate(), entity.getEndDate(), entity.isCompleted(), entity.getOrderIndex(), new UserId(entity.getCreatedBy()), entity.getCreatedAt(), entity.getCompletedAt());
    }

    private static ProjectEvaluation toDomain(ProjectEvaluationJpaEntity entity) {
        return new ProjectEvaluation(entity.getId(), new UserId(entity.getReviewerId()), entity.getScore(), entity.getComments(), entity.getEvaluatedAt());
    }

    private static ProjectComment toDomain(ProjectCommentJpaEntity entity) {
        return new ProjectComment(entity.getId(), new UserId(entity.getAuthorId()), entity.getContent(), entity.getKind(),
                entity.getCreatedAt(), entity.getEditedAt(), entity.getDeletedAt(), entity.getStageId());
    }

    private static ProjectTimelineEvent toDomain(ProjectTimelineEventJpaEntity entity) {
        return new ProjectTimelineEvent(entity.getId(), entity.getType(), entity.getDescription(), new UserId(entity.getActorId()), entity.getOccurredAt());
    }

    private static ProjectKpi toDomain(ProjectKpiJpaEntity entity) {
        return new ProjectKpi(entity.getId(), entity.getCode(), entity.getName(), entity.getValue(), entity.getMeasuredAt());
    }

    private static ProjectMemberJpaEntity toEntity(ProjectMember member, ProjectJpaEntity project) {
        ProjectMemberJpaEntity entity = new ProjectMemberJpaEntity();
        entity.setId(member.id());
        entity.setProject(project);
        entity.setUserId(member.userId().value());
        entity.setRole(member.role());
        entity.setActive(member.active());
        entity.setJoinedAt(member.joinedAt());
        entity.setRemovedAt(member.removedAt());
        return entity;
    }

    private static ProjectDocumentJpaEntity toEntity(ProjectDocument document, ProjectJpaEntity project) {
        ProjectDocumentJpaEntity entity = new ProjectDocumentJpaEntity();
        entity.setId(document.id().value());
        entity.setProject(project);
        entity.setFileName(document.fileName());
        entity.setFileUrl(document.fileUrl());
        entity.setContentType(document.contentType());
        entity.setSize(document.size());
        entity.setDocumentType(document.documentType());
        entity.setUploadedBy(document.uploadedBy().value());
        entity.setUploadedAt(document.uploadedAt());
        entity.setFeedbackId(document.feedbackId());
        return entity;
    }

    private static ProjectStageJpaEntity toEntity(ProjectStage stage, ProjectJpaEntity project) {
        ProjectStageJpaEntity entity = new ProjectStageJpaEntity();
        entity.setId(stage.id());
        entity.setProject(project);
        entity.setName(stage.name());
        entity.setDescription(stage.description());
        entity.setStartDate(stage.startDate());
        entity.setEndDate(stage.endDate());
        entity.setCompleted(stage.completed());
        entity.setOrderIndex(stage.orderIndex());
        entity.setCreatedBy(stage.createdBy().value());
        entity.setCreatedAt(stage.createdAt());
        entity.setCompletedAt(stage.completedAt());
        return entity;
    }

    private static ProjectEvaluationJpaEntity toEntity(ProjectEvaluation evaluation, ProjectJpaEntity project) {
        ProjectEvaluationJpaEntity entity = new ProjectEvaluationJpaEntity();
        entity.setId(evaluation.id());
        entity.setProject(project);
        entity.setReviewerId(evaluation.reviewerId().value());
        entity.setScore(evaluation.score());
        entity.setComments(evaluation.comments());
        entity.setEvaluatedAt(evaluation.evaluatedAt());
        return entity;
    }

    private static ProjectCommentJpaEntity toEntity(ProjectComment comment, ProjectJpaEntity project) {
        ProjectCommentJpaEntity entity = new ProjectCommentJpaEntity();
        entity.setId(comment.id());
        entity.setProject(project);
        entity.setAuthorId(comment.authorId().value());
        entity.setContent(comment.content());
        entity.setKind(comment.kind());
        entity.setCreatedAt(comment.createdAt());
        entity.setEditedAt(comment.editedAt());
        entity.setDeletedAt(comment.deletedAt());
        entity.setStageId(comment.stageId());
        return entity;
    }

    private static ProjectTimelineEventJpaEntity toEntity(ProjectTimelineEvent event, ProjectJpaEntity project) {
        ProjectTimelineEventJpaEntity entity = new ProjectTimelineEventJpaEntity();
        entity.setId(event.id());
        entity.setProject(project);
        entity.setType(event.type());
        entity.setDescription(event.description());
        entity.setActorId(event.actorId().value());
        entity.setOccurredAt(event.occurredAt());
        return entity;
    }

    private static ProjectKpiJpaEntity toEntity(ProjectKpi kpi, ProjectJpaEntity project) {
        ProjectKpiJpaEntity entity = new ProjectKpiJpaEntity();
        entity.setId(kpi.id());
        entity.setProject(project);
        entity.setCode(kpi.code());
        entity.setName(kpi.name());
        entity.setValue(kpi.value());
        entity.setMeasuredAt(kpi.measuredAt());
        return entity;
    }

    private static Set<String> tagsToSet(String tags) {
        if (tags == null || tags.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static String setToTags(Set<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return null;
        }
        return String.join(",", tags);
    }
}
