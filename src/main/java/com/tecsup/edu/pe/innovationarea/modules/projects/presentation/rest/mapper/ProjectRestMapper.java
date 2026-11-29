package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddProjectCommentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddProjectDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddProjectKpiCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddProjectMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddProjectStageCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AssignProjectMentorCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.ChangeProjectStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.CompleteProjectStageCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.CreateProjectCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.CreateInnovationLineCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UpdateInnovationLineCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.DeleteProjectCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.EvaluateProjectCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.RemoveProjectDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.RemoveProjectMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UpdateProjectCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UploadProjectDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query.SearchProjectsQuery;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.InnovationLineResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectCommentResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectDocumentResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectEvaluationResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectKpiResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectMemberResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectStageResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectTeamCandidateResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectTimelineActorResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectTimelineEventResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AddProjectCommentRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AddProjectDocumentRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AddProjectKpiRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AddProjectMemberRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AddProjectStageRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AssignProjectMentorRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.ChangeProjectStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.CreateProjectRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.CreateInnovationLineRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.UpdateInnovationLineRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.EvaluateProjectRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.UpdateProjectRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.InnovationLineResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectCommentResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectDocumentResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectEvaluationResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectKpiResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectMemberResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectStageResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectTeamCandidateResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectTimelineActorResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectTimelineEventResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.UUID;

public final class ProjectRestMapper {

    private ProjectRestMapper() {
    }

    public static CreateProjectCommand toCommand(CreateProjectRequest request, UUID actorId) {
        return new CreateProjectCommand(request.name(), request.description(), request.executiveSummary(), request.innovationLineCode(), request.visibility(), request.campusCode(), request.careerCode(), request.startDate(), request.endDate(), request.tags(), actorId);
    }

    public static CreateInnovationLineCommand toCommand(CreateInnovationLineRequest request, UUID actorId) {
        return new CreateInnovationLineCommand(request.code(), request.name(), request.description(), actorId);
    }

    public static UpdateInnovationLineCommand toCommand(UUID id, UpdateInnovationLineRequest request, UUID actorId) {
        return new UpdateInnovationLineCommand(id, request.name(), request.description(), request.active(), actorId);
    }

    public static UpdateProjectCommand toCommand(UUID projectId, UpdateProjectRequest request, UUID actorId) {
        return new UpdateProjectCommand(projectId, request.name(), request.description(), request.executiveSummary(), request.innovationLineCode(), request.visibility(), request.campusCode(), request.careerCode(), request.startDate(), request.endDate(), request.tags(), actorId);
    }

    public static ChangeProjectStatusCommand toCommand(UUID projectId, ChangeProjectStatusRequest request, UUID actorId) {
        return new ChangeProjectStatusCommand(projectId, request.status(), request.reason(), actorId);
    }

    public static DeleteProjectCommand toDeleteCommand(UUID projectId, UUID actorId) {
        return new DeleteProjectCommand(projectId, actorId);
    }

    public static AddProjectMemberCommand toCommand(UUID projectId, AddProjectMemberRequest request, UUID actorId) {
        return new AddProjectMemberCommand(projectId, request.userId(), request.role(), actorId);
    }

    public static AssignProjectMentorCommand toCommand(UUID projectId, AssignProjectMentorRequest request, UUID actorId) {
        return new AssignProjectMentorCommand(projectId, request.mentorId(), actorId);
    }

    public static RemoveProjectMemberCommand toRemoveMemberCommand(UUID projectId, UUID userId, UUID actorId) {
        return new RemoveProjectMemberCommand(projectId, userId, actorId);
    }

    public static AddProjectStageCommand toCommand(UUID projectId, AddProjectStageRequest request, UUID actorId) {
        return new AddProjectStageCommand(projectId, request.name(), request.description(), request.startDate(), request.endDate(), request.orderIndex(), actorId);
    }

    public static CompleteProjectStageCommand toCompleteStageCommand(UUID projectId, UUID stageId, UUID actorId) {
        return new CompleteProjectStageCommand(projectId, stageId, actorId);
    }

    public static AddProjectDocumentCommand toCommand(UUID projectId, AddProjectDocumentRequest request, UUID actorId) {
        return new AddProjectDocumentCommand(projectId, request.fileName(), request.fileUrl(), request.contentType(), request.size(), request.documentType(), actorId);
    }

    public static UploadProjectDocumentCommand toCommand(UUID projectId, MultipartFile file, String documentType, UUID actorId) {
        try {
            return new UploadProjectDocumentCommand(projectId, file.getOriginalFilename(), file.getContentType(), file.getSize(), documentType, file.getInputStream(), actorId);
        } catch (IOException exception) {
            throw new BusinessException("PROJECT_DOCUMENT_READ_ERROR", "Project document could not be read");
        }
    }

    public static RemoveProjectDocumentCommand toRemoveDocumentCommand(UUID projectId, UUID documentId, UUID actorId) {
        return new RemoveProjectDocumentCommand(projectId, documentId, actorId);
    }

    public static AddProjectCommentCommand toCommand(UUID projectId, AddProjectCommentRequest request, UUID actorId) {
        return new AddProjectCommentCommand(projectId, request.content(), actorId);
    }

    public static AddProjectKpiCommand toCommand(UUID projectId, AddProjectKpiRequest request, UUID actorId) {
        return new AddProjectKpiCommand(projectId, request.code(), request.name(), request.value(), actorId);
    }

    public static EvaluateProjectCommand toCommand(UUID projectId, EvaluateProjectRequest request, UUID actorId) {
        return new EvaluateProjectCommand(projectId, request.score(), request.comments(), actorId);
    }

    public static SearchProjectsQuery toQuery(String search, String status, String innovationLineCode, String campusCode, String careerCode, UUID ownerId, UUID memberId, UUID mentorId, String tag, LocalDate startFrom, LocalDate endTo, LocalDate availableOn, LocalDate createdFrom, LocalDate createdTo, int page, int size, String sort) {
        return new SearchProjectsQuery(search, status, innovationLineCode, campusCode, careerCode, ownerId, memberId, mentorId, tag, startFrom, endTo, availableOn, createdFrom, createdTo, page, size, sort);
    }

    public static ProjectResponse toResponse(ProjectResult result) {
        return new ProjectResponse(
                result.id(),
                result.name(),
                result.description(),
                result.executiveSummary(),
                result.innovationLineId(),
                result.status(),
                result.visibility(),
                result.campusCode(),
                result.careerCode(),
                result.startDate(),
                result.endDate(),
                result.version(),
                result.tags(),
                result.deleted(),
                result.createdBy(),
                result.updatedBy(),
                result.createdAt(),
                result.updatedAt(),
                result.members().stream().map(ProjectRestMapper::toResponse).toList(),
                result.stages().stream().map(ProjectRestMapper::toResponse).toList(),
                result.documents().stream().map(ProjectRestMapper::toResponse).toList(),
                result.evaluations().stream().map(ProjectRestMapper::toResponse).toList(),
                result.comments().stream().map(ProjectRestMapper::toResponse).toList(),
                result.timeline().stream().map(ProjectRestMapper::toResponse).toList(),
                result.kpis().stream().map(ProjectRestMapper::toResponse).toList()
        );
    }

    public static PageResponse<ProjectSummaryResponse> toResponse(PagedResult<ProjectSummaryResult> result) {
        return new PageResponse<>(
                result.content().stream().map(ProjectRestMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.first(),
                result.last()
        );
    }

    public static PageResponse<ProjectTeamCandidateResponse> toTeamCandidateResponse(PagedResult<ProjectTeamCandidateResult> result) {
        return new PageResponse<>(
                result.content().stream().map(ProjectRestMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.first(),
                result.last()
        );
    }

    public static InnovationLineResponse toResponse(InnovationLineResult result) {
        return new InnovationLineResponse(result.id(), result.code(), result.name(), result.description(),
                result.active(), result.createdAt(), result.updatedAt());
    }

    public static ProjectSummaryResponse toResponse(ProjectSummaryResult result) {
        return new ProjectSummaryResponse(result.id(), result.name(), result.executiveSummary(), result.innovationLineId(), result.status(), result.visibility(), result.campusCode(), result.careerCode(), result.startDate(), result.endDate(), result.version(), result.tags(), result.createdBy(), result.createdAt(), result.updatedAt());
    }

    public static ProjectTeamCandidateResponse toResponse(ProjectTeamCandidateResult result) {
        return new ProjectTeamCandidateResponse(result.id(), result.name(), result.description(), result.campusCode(), result.status(), result.memberCount(), result.tags(), result.createdAt(), result.updatedAt());
    }

    public static ProjectMemberResponse toResponse(ProjectMemberResult result) {
        return new ProjectMemberResponse(result.id(), result.userId(), result.role(), result.active(), result.joinedAt(), result.removedAt(), result.fullName(), result.photoUrl());
    }

    public static ProjectStageResponse toResponse(ProjectStageResult result) {
        return new ProjectStageResponse(result.id(), result.name(), result.description(), result.startDate(), result.endDate(), result.completed(), result.orderIndex(), result.createdBy(), result.createdAt(), result.completedAt());
    }

    public static ProjectDocumentResponse toResponse(ProjectDocumentResult result) {
        return new ProjectDocumentResponse(result.id(), result.fileName(), result.fileUrl(), result.contentType(),
                result.size(), result.documentType(), result.uploadedBy(), result.uploadedAt(), result.feedbackId());
    }

    public static ProjectEvaluationResponse toResponse(ProjectEvaluationResult result) {
        return new ProjectEvaluationResponse(result.id(), result.reviewerId(), result.score(), result.comments(), result.evaluatedAt());
    }

    public static ProjectCommentResponse toResponse(ProjectCommentResult result) {
        return new ProjectCommentResponse(result.id(), result.authorId(), result.content(), result.kind(),
                result.createdAt(), result.editedAt(), result.stageId(), result.attachments().stream()
                        .map(ProjectRestMapper::toResponse).toList());
    }

    public static ProjectTimelineEventResponse toResponse(ProjectTimelineEventResult result) {
        return new ProjectTimelineEventResponse(result.id(), result.type(), result.description(), result.actorId(), toResponse(result.actor()), result.occurredAt());
    }

    private static ProjectTimelineActorResponse toResponse(ProjectTimelineActorResult result) {
        if (result == null) {
            return null;
        }
        return new ProjectTimelineActorResponse(result.id(), result.fullName(), result.institutionalEmail(), result.userType(), result.campusCode(), result.photoUrl());
    }

    public static ProjectKpiResponse toResponse(ProjectKpiResult result) {
        return new ProjectKpiResponse(result.id(), result.code(), result.name(), result.value(), result.measuredAt());
    }
}
