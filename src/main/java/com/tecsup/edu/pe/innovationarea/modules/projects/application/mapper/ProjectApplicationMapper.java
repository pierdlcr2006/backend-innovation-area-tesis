package com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort.MemberProfile;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.InnovationLineResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectCommentResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectDocumentResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectEvaluationResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectKpiResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectMemberResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectStageResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectTimelineEventResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.InnovationLine;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectComment;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectDocument;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectEvaluation;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectKpi;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMember;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectStage;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectTimelineEvent;

public final class ProjectApplicationMapper {

    private ProjectApplicationMapper() {
    }

    public static ProjectResult toResult(Project project) {
        return toResult(project, java.util.Map.of());
    }

    public static ProjectResult toResult(Project project, java.util.Map<java.util.UUID, MemberProfile> profiles) {
        return new ProjectResult(
                project.id().value(),
                project.name(),
                project.description(),
                project.executiveSummary(),
                project.innovationLineId().value(),
                project.status().name(),
                project.visibility().name(),
                project.campusCode().value(),
                project.careerCode().value(),
                project.startDate(),
                project.endDate(),
                project.version().value(),
                project.tags(),
                project.deleted(),
                project.createdBy().value(),
                project.updatedBy().value(),
                project.createdAt(),
                project.updatedAt(),
                project.members().stream().map(member -> toResult(member, profiles.get(member.userId().value()))).toList(),
                project.stages().stream().map(ProjectApplicationMapper::toResult).toList(),
                project.documents().stream().filter(document -> document.feedbackId() == null ||
                        project.comments().stream().anyMatch(comment -> comment.id().equals(document.feedbackId())
                                && comment.deletedAt() == null)).map(ProjectApplicationMapper::toResult).toList(),
                project.evaluations().stream().map(ProjectApplicationMapper::toResult).toList(),
                project.comments().stream().filter(comment -> comment.deletedAt() == null)
                        .map(comment -> toResult(comment, project.documents())).toList(),
                project.timelineEvents().stream().map(ProjectApplicationMapper::toResult).toList(),
                project.kpis().stream().map(ProjectApplicationMapper::toResult).toList()
        );
    }

    public static ProjectSummaryResult toSummary(Project project) {
        return new ProjectSummaryResult(
                project.id().value(),
                project.name(),
                project.executiveSummary(),
                project.innovationLineId().value(),
                project.status().name(),
                project.visibility().name(),
                project.campusCode().value(),
                project.careerCode().value(),
                project.startDate(),
                project.endDate(),
                project.version().value(),
                project.tags(),
                project.createdBy().value(),
                project.createdAt(),
                project.updatedAt()
        );
    }

    public static InnovationLineResult toResult(InnovationLine innovationLine) {
        return new InnovationLineResult(
                innovationLine.id().value(),
                innovationLine.code(),
                innovationLine.name(),
                innovationLine.description(),
                innovationLine.active(),
                innovationLine.createdAt(),
                innovationLine.updatedAt()
        );
    }

    private static ProjectMemberResult toResult(ProjectMember member, MemberProfile profile) {
        return new ProjectMemberResult(
                member.id(),
                member.userId().value(),
                member.role().name(),
                member.active(),
                member.joinedAt(),
                member.removedAt(),
                profile == null ? null : profile.fullName(),
                profile == null ? null : profile.photoUrl()
        );
    }

    private static ProjectDocumentResult toResult(ProjectDocument document) {
        return new ProjectDocumentResult(
                document.id().value(),
                document.fileName(),
                document.fileUrl(),
                document.contentType(),
                document.size(),
                document.documentType().name(),
                document.uploadedBy().value(),
                document.uploadedAt(),
                document.feedbackId()
        );
    }

    private static ProjectStageResult toResult(ProjectStage stage) {
        return new ProjectStageResult(
                stage.id(),
                stage.name(),
                stage.description(),
                stage.startDate(),
                stage.endDate(),
                stage.completed(),
                stage.orderIndex(),
                stage.createdBy().value(),
                stage.createdAt(),
                stage.completedAt()
        );
    }

    private static ProjectEvaluationResult toResult(ProjectEvaluation evaluation) {
        return new ProjectEvaluationResult(
                evaluation.id(),
                evaluation.reviewerId().value(),
                evaluation.score(),
                evaluation.comments(),
                evaluation.evaluatedAt()
        );
    }

    private static ProjectCommentResult toResult(ProjectComment comment, java.util.List<ProjectDocument> documents) {
        return new ProjectCommentResult(
                comment.id(),
                comment.authorId().value(),
                comment.content(),
                comment.kind().name(),
                comment.createdAt(),
                comment.editedAt(),
                comment.stageId(),
                documents.stream().filter(document -> comment.id().equals(document.feedbackId()))
                        .map(ProjectApplicationMapper::toResult).toList()
        );
    }

    private static ProjectTimelineEventResult toResult(ProjectTimelineEvent event) {
        return new ProjectTimelineEventResult(
                event.id(),
                event.type().name(),
                event.description(),
                event.actorId().value(),
                null,
                event.occurredAt()
        );
    }

    private static ProjectKpiResult toResult(ProjectKpi kpi) {
        return new ProjectKpiResult(
                kpi.id(),
                kpi.code(),
                kpi.name(),
                kpi.value(),
                kpi.measuredAt()
        );
    }
}
