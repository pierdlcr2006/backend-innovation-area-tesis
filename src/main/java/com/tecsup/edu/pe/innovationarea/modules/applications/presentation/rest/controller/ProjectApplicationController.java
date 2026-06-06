package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.CreateProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.ListMyProjectApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.ReviewProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.SearchProjectApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.SubmitProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.UploadApplicationDocumentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.WithdrawProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.CreateProjectApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.ReviewProjectApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ProjectApplicationResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ProjectApplicationSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.mapper.ApplicationRestMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/applications")
@Tag(name = "Project Applications", description = "Institutional project applications and proposal review workflow.")
public class ProjectApplicationController {

    private final CreateProjectApplicationUseCase createProjectApplicationUseCase;
    private final GetProjectApplicationUseCase getProjectApplicationUseCase;
    private final SearchProjectApplicationsUseCase searchProjectApplicationsUseCase;
    private final ListMyProjectApplicationsUseCase listMyProjectApplicationsUseCase;
    private final SubmitProjectApplicationUseCase submitProjectApplicationUseCase;
    private final ReviewProjectApplicationUseCase reviewProjectApplicationUseCase;
    private final WithdrawProjectApplicationUseCase withdrawProjectApplicationUseCase;
    private final UploadApplicationDocumentUseCase uploadApplicationDocumentUseCase;

    public ProjectApplicationController(CreateProjectApplicationUseCase createProjectApplicationUseCase,
                                        GetProjectApplicationUseCase getProjectApplicationUseCase,
                                        SearchProjectApplicationsUseCase searchProjectApplicationsUseCase,
                                        ListMyProjectApplicationsUseCase listMyProjectApplicationsUseCase,
                                        SubmitProjectApplicationUseCase submitProjectApplicationUseCase,
                                        ReviewProjectApplicationUseCase reviewProjectApplicationUseCase,
                                        WithdrawProjectApplicationUseCase withdrawProjectApplicationUseCase,
                                        UploadApplicationDocumentUseCase uploadApplicationDocumentUseCase) {
        this.createProjectApplicationUseCase = createProjectApplicationUseCase;
        this.getProjectApplicationUseCase = getProjectApplicationUseCase;
        this.searchProjectApplicationsUseCase = searchProjectApplicationsUseCase;
        this.listMyProjectApplicationsUseCase = listMyProjectApplicationsUseCase;
        this.submitProjectApplicationUseCase = submitProjectApplicationUseCase;
        this.reviewProjectApplicationUseCase = reviewProjectApplicationUseCase;
        this.withdrawProjectApplicationUseCase = withdrawProjectApplicationUseCase;
        this.uploadApplicationDocumentUseCase = uploadApplicationDocumentUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('APPLICATION_REVIEW')")
    @Operation(summary = "Search project applications with filters and pagination")
    public ResponseEntity<ApiResponse<PageResponse<ProjectApplicationSummaryResponse>>> search(
            @RequestParam(required = false) String q,
            @Parameter(description = "Application lifecycle status", schema = @Schema(allowableValues = {
                    "DRAFT", "SUBMITTED", "UNDER_REVIEW", "PRE_SELECTED", "ACCEPTED", "REJECTED", "WITHDRAWN", "CONVERTED_TO_PROJECT"
            })) @RequestParam(required = false) String status,
            @Parameter(description = "Application origin type", schema = @Schema(allowableValues = {
                    "OPEN_CALL", "TEACHER_REFERRAL", "CHALLENGE"
            })) @RequestParam(required = false) String originType,
            @RequestParam(required = false) UUID eventEditionId,
            @RequestParam(required = false) UUID callId,
            @RequestParam(required = false) UUID challengeId,
            @RequestParam(required = false) String campusCode,
            @RequestParam(required = false) String innovationLineCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var result = searchProjectApplicationsUseCase.search(ApplicationRestMapper.toQuery(q, status, originType,
                eventEditionId, callId, challengeId, campusCode, innovationLineCode, page, size));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toPageResponse(result)));
    }

    @GetMapping("/me")
    @PreAuthorize("hasAuthority('APPLICATION_READ_OWN')")
    @Operation(summary = "List authenticated user's project applications")
    public ResponseEntity<ApiResponse<List<ProjectApplicationSummaryResponse>>> listMine(@AuthenticationPrincipal AuthenticatedUser actor) {
        var result = listMyProjectApplicationsUseCase.listByApplicant(actor.id()).stream()
                .map(ApplicationRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/{applicationId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('APPLICATION_REVIEW')")
    @Operation(summary = "Get project application detail")
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> get(@PathVariable UUID applicationId) {
        var result = getProjectApplicationUseCase.getById(applicationId);
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('APPLICATION_CREATE')")
    @Operation(summary = "Create project application draft or teacher referral")
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> create(@Valid @RequestBody CreateProjectApplicationRequest request,
                                                                          @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createProjectApplicationUseCase.create(ApplicationRestMapper.toCommand(request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @PostMapping(value = "/{applicationId:[0-9a-fA-F\\-]{36}}/documents/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('APPLICATION_UPDATE_OWN')")
    @Operation(summary = "Upload application proposal document")
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> uploadDocument(
            @PathVariable UUID applicationId,
            @RequestPart("file") MultipartFile file,
            @Parameter(description = "Application document type. Defaults to PROPOSAL when omitted.", schema = @Schema(allowableValues = {
                    "PROPOSAL", "ANNEX", "EVIDENCE"
            })) @RequestParam(required = false) String documentType,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        var result = uploadApplicationDocumentUseCase.upload(ApplicationRestMapper.toCommand(applicationId, file, documentType, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @PostMapping("/{applicationId:[0-9a-fA-F\\-]{36}}/submit")
    @PreAuthorize("hasAuthority('APPLICATION_SUBMIT')")
    @Operation(summary = "Submit project application for review")
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> submit(@PathVariable UUID applicationId,
                                                                          @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = submitProjectApplicationUseCase.submit(ApplicationRestMapper.toCommand(applicationId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @PostMapping("/{applicationId:[0-9a-fA-F\\-]{36}}/review")
    @PreAuthorize("hasAuthority('APPLICATION_REVIEW') and (#request.decision == null or ((#request.decision.toUpperCase() != 'ACCEPTED' or hasAuthority('APPLICATION_ACCEPT')) and (#request.decision.toUpperCase() != 'REJECTED' or hasAuthority('APPLICATION_REJECT'))))")
    @Operation(summary = "Review, preselect, accept or reject project application")
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> review(@PathVariable UUID applicationId,
                                                                          @Valid @RequestBody ReviewProjectApplicationRequest request,
                                                                          @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = reviewProjectApplicationUseCase.review(ApplicationRestMapper.toCommand(applicationId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @PostMapping("/{applicationId:[0-9a-fA-F\\-]{36}}/withdraw")
    @PreAuthorize("hasAuthority('APPLICATION_UPDATE_OWN')")
    @Operation(summary = "Withdraw authenticated user's application")
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> withdraw(@PathVariable UUID applicationId,
                                                                            @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = withdrawProjectApplicationUseCase.withdraw(ApplicationRestMapper.toCommand(applicationId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }
}
