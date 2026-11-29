package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.mapper;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.ApplicationMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.CreateProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.ReviewProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.SubmitProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.UpdateProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.UploadApplicationDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.SearchApplicationMemberCandidatesQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.SearchProjectApplicationsQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.GetMyApplicationHistoryQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationDocumentResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationMemberCandidateResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationMemberResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationReviewResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ApplicationRequirementsResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.ApplicationMemberRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.CreateInnovationChallengeApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.CreatePitchOpenCallApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.CreatePitchTeacherReferralApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.ReviewProjectApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.UpdateProjectApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ApplicationDocumentResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ApplicationMemberCandidateResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ApplicationMemberResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ApplicationReviewResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ApplicationRequirementsResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ApplicationDocumentRequirementResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ProjectApplicationResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ProjectApplicationSummaryResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public final class ApplicationRestMapper {

    private static final String OPEN_CALL = "OPEN_CALL";
    private static final String TEACHER_REFERRAL = "TEACHER_REFERRAL";
    private static final String CHALLENGE = "CHALLENGE";

    private ApplicationRestMapper() {
    }

    public static CreateProjectApplicationCommand toCommand(CreatePitchOpenCallApplicationRequest request,
                                                            UUID editionId, MultipartFile file, UUID actorId) {
        return toCreateCommand(request.title(), request.problem(), request.solution(), request.expectedImpact(),
                OPEN_CALL, editionId, null, null, null,
                request.campusCode(), request.careerCode(), null, request.members(), file, actorId, request.teamId());
    }

    public static CreateProjectApplicationCommand toCommand(CreatePitchTeacherReferralApplicationRequest request,
                                                            UUID editionId, MultipartFile file, UUID actorId) {
        return toCreateCommand(request.title(), request.problem(), request.solution(), request.expectedImpact(),
                TEACHER_REFERRAL, editionId, null, null, null,
                request.campusCode(), request.careerCode(), actorId, request.members(), file, actorId, null);
    }

    public static CreateProjectApplicationCommand toCommand(CreateInnovationChallengeApplicationRequest request,
                                                            UUID editionId, MultipartFile file, UUID actorId) {
        return toCreateCommand(request.title(), request.problem(), request.solution(), request.expectedImpact(),
                CHALLENGE, editionId, null, request.challengeId(), null,
                request.campusCode(), request.careerCode(), null, request.members(), file, actorId, request.teamId());
    }

    private static CreateProjectApplicationCommand toCreateCommand(String title, String problem, String solution,
                                                                   String expectedImpact, String originType,
                                                                   UUID eventEditionId, UUID callId, UUID challengeId,
                                                                   String innovationLineCode, String campusCode,
                                                                   String careerCode, UUID teacherReferrerUserId,
                                                                   List<ApplicationMemberRequest> members,
                                                                   MultipartFile file, UUID actorId, UUID teamId) {
        try {
            return new CreateProjectApplicationCommand(title, problem, solution, expectedImpact, originType,
                    eventEditionId, callId, challengeId, innovationLineCode, campusCode, careerCode,
                    teacherReferrerUserId, toMemberCommands(members), file == null ? null : file.getOriginalFilename(),
                    file == null ? null : file.getContentType(), file == null ? 0 : file.getSize(),
                    file == null ? null : file.getInputStream(), actorId, teamId);
        } catch (IOException exception) {
            throw new IllegalArgumentException("Application document could not be read", exception);
        }
    }

    public static SubmitProjectApplicationCommand toCommand(UUID applicationId, UUID actorId) {
        return new SubmitProjectApplicationCommand(applicationId, actorId);
    }

    public static UpdateProjectApplicationCommand toCommand(UUID applicationId, UpdateProjectApplicationRequest request,
                                                            UUID actorId) {
        return new UpdateProjectApplicationCommand(applicationId, request.title(), request.problem(),
                request.solution(), request.expectedImpact(), request.campusCode(), request.careerCode(),
                toMemberCommands(request.members()), actorId);
    }

    public static ReviewProjectApplicationCommand toCommand(UUID applicationId, ReviewProjectApplicationRequest request,
                                                            UUID actorId) {
        return new ReviewProjectApplicationCommand(applicationId, request.decision(), request.score(), request.comments(),
                actorId);
    }

    public static SearchProjectApplicationsQuery toQuery(String q, String status, String originType, UUID eventEditionId,
                                                         UUID callId, UUID challengeId, String campusCode,
                                                         String innovationLineCode, int page, int size) {
        return new SearchProjectApplicationsQuery(q, status, originType, eventEditionId, callId, challengeId,
                campusCode, innovationLineCode, page, size);
    }

    public static GetMyApplicationHistoryQuery toHistoryQuery(UUID actorId, String status, int page, int size) {
        return new GetMyApplicationHistoryQuery(actorId, status, page, size);
    }

    public static SearchApplicationMemberCandidatesQuery toMemberCandidateQuery(UUID editionId, UUID actorId, String q,
                                                                                String campusCode, String careerCode,
                                                                                int page, int size, String sort) {
        return new SearchApplicationMemberCandidatesQuery(editionId, actorId, q, campusCode, careerCode, page, size, sort);
    }

    public static UploadApplicationDocumentCommand toCommand(UUID applicationId, MultipartFile file, String documentType,
                                                            UUID actorId) {
        try {
            return new UploadApplicationDocumentCommand(applicationId, file.getOriginalFilename(), file.getContentType(),
                    file.getSize(), file.getInputStream(), documentType, actorId);
        } catch (IOException exception) {
            throw new IllegalArgumentException("Application document could not be read", exception);
        }
    }

    public static ProjectApplicationResponse toResponse(ProjectApplicationResult result) {
        return new ProjectApplicationResponse(result.id(), result.title(), result.problem(), result.solution(),
                result.expectedImpact(), result.originType(), result.status(), result.eventEditionId(), result.callId(),
                result.challengeId(), result.innovationLineCode(), result.campusCode(), result.careerCode(),
                result.applicantUserId(), result.teacherReferrerUserId(), result.createdBy(), result.updatedBy(),
                result.createdAt(), result.updatedAt(), result.submittedAt(),
                result.members().stream().map(ApplicationRestMapper::toResponse).toList(),
                result.documents().stream().map(ApplicationRestMapper::toResponse).toList(),
                result.reviews().stream().map(ApplicationRestMapper::toResponse).toList());
    }

    public static ApplicationRequirementsResponse toResponse(ApplicationRequirementsResult result) {
        return new ApplicationRequirementsResponse(result.eligible(), result.blockingReasons(), result.originType(),
                result.eventType(), result.eventName(), result.editionId(), result.editionName(),
                result.editionStartDate(), result.editionEndDate(), result.callId(), result.callTitle(), result.callDescription(), result.callStartDate(), result.callEndDate(),
                result.callRules(), result.callRequirements(), result.maxTeamSize(), result.challengeId(),
                result.challengeTitle(), result.challengeProblem(), result.challengeExpectedOutcome(),
                result.challengeSponsor(), result.innovationLineCode(), result.documentRequirements().stream()
                .map(document -> new ApplicationDocumentRequirementResponse(document.documentType(),
                        document.maxFileSizeBytes(), document.allowedExtensions(), document.allowedContentTypes()))
                .toList());
    }

    public static PageResponse<ProjectApplicationSummaryResponse> toPageResponse(PagedResult<ProjectApplicationSummaryResult> result) {
        return new PageResponse<>(
                result.content().stream().map(ApplicationRestMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.first(),
                result.last()
        );
    }

    public static ProjectApplicationSummaryResponse toResponse(ProjectApplicationSummaryResult result) {
        return new ProjectApplicationSummaryResponse(result.id(), result.title(), result.originType(), result.status(),
                result.eventName(), result.editionName(), result.callTitle(), result.challengeTitle(), result.applicantName(),
                result.eventEditionId(), result.callId(), result.challengeId(), result.innovationLineCode(),
                result.campusCode(), result.careerCode(), result.applicantUserId(), result.teamId(), result.teacherReferrerUserId(),
                result.memberCount(), result.documentCount(), result.createdAt(), result.updatedAt(), result.submittedAt(),
                availableActions(result.status()));
    }

    private static List<String> availableActions(String status) {
        if ("SUBMITTED".equals(status)) {
            return List.of("VIEW", "EDIT", "WITHDRAW", "ATTACH_DOCUMENT");
        }
        if ("OBSERVED".equals(status)) {
            return List.of("VIEW", "EDIT", "ATTACH_DOCUMENT", "RESUBMIT");
        }
        return List.of("VIEW");
    }

    public static PageResponse<ApplicationMemberCandidateResponse> toMemberCandidatePageResponse(PagedResult<ApplicationMemberCandidateResult> result) {
        return new PageResponse<>(
                result.content().stream().map(ApplicationRestMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.first(),
                result.last()
        );
    }

    private static ApplicationMemberCandidateResponse toResponse(ApplicationMemberCandidateResult result) {
        return new ApplicationMemberCandidateResponse(result.id(), result.fullName(), result.institutionalEmail(),
                result.dni(), result.phone(), result.userType(), result.campusCode(), result.careerCode(),
                result.areaCode(), result.photoUrl());
    }

    private static ApplicationMemberCommand toCommand(ApplicationMemberRequest request) {
        return new ApplicationMemberCommand(request.userId());
    }

    private static ApplicationMemberResponse toResponse(ApplicationMemberResult result) {
        return new ApplicationMemberResponse(result.id(), result.userId(), result.createdAt());
    }

    private static List<ApplicationMemberCommand> toMemberCommands(List<ApplicationMemberRequest> members) {
        if (members == null) {
            return List.of();
        }
        return members.stream().map(ApplicationRestMapper::toCommand).toList();
    }

    private static ApplicationDocumentResponse toResponse(ApplicationDocumentResult result) {
        return new ApplicationDocumentResponse(result.id(), result.fileName(), result.fileUrl(), result.contentType(),
                result.fileSize(), result.documentType(), result.uploadedBy(), result.uploadedAt());
    }

    private static ApplicationReviewResponse toResponse(ApplicationReviewResult result) {
        return new ApplicationReviewResponse(result.id(), result.reviewerId(), result.decision(), result.score(),
                result.comments(), result.reviewedAt());
    }
}
