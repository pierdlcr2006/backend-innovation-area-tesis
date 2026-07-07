package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.CreateProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetMyProjectApplicationForEditionUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.CreateInnovationChallengeApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.CreatePitchOpenCallApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request.CreatePitchTeacherReferralApplicationRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ProjectApplicationResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ProjectApplicationSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.mapper.ApplicationRestMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/v1/event-editions/{editionId}/applications")
@Tag(name = "Project Applications", description = "Institutional project applications and proposal review workflow.")
public class EventEditionApplicationController {

    private final CreateProjectApplicationUseCase createProjectApplicationUseCase;
    private final GetMyProjectApplicationForEditionUseCase getMyProjectApplicationForEditionUseCase;

    public EventEditionApplicationController(CreateProjectApplicationUseCase createProjectApplicationUseCase,
                                             GetMyProjectApplicationForEditionUseCase getMyProjectApplicationForEditionUseCase) {
        this.createProjectApplicationUseCase = createProjectApplicationUseCase;
        this.getMyProjectApplicationForEditionUseCase = getMyProjectApplicationForEditionUseCase;
    }

    @GetMapping("/me")
    @PreAuthorize("hasAuthority('APPLICATION_READ_OWN')")
    @Operation(summary = "Get authenticated user's application for an event edition")
    public ResponseEntity<ApiResponse<ProjectApplicationSummaryResponse>> getMineForEdition(
            @PathVariable UUID editionId,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        var response = getMyProjectApplicationForEditionUseCase.get(actor.id(), editionId)
                .map(ApplicationRestMapper::toResponse)
                .orElse(null);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping(value = "/pitch-competition/open-call", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('APPLICATION_CREATE')")
    @Operation(summary = "Submit Pitch Competition open call application with proposal document")
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> createPitchOpenCall(
            @PathVariable UUID editionId,
            @Valid @RequestPart("application") CreatePitchOpenCallApplicationRequest request,
            @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        var result = createProjectApplicationUseCase.create(ApplicationRestMapper.toCommand(request, editionId, file, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @PostMapping(value = "/pitch-competition/teacher-referral", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('APPLICATION_CREATE')")
    @Operation(summary = "Submit Pitch Competition teacher referral with proposal document")
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> createPitchTeacherReferral(
            @PathVariable UUID editionId,
            @Valid @RequestPart("application") CreatePitchTeacherReferralApplicationRequest request,
            @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        var result = createProjectApplicationUseCase.create(ApplicationRestMapper.toCommand(request, editionId, file, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }

    @PostMapping(value = "/innovation-challenge", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('APPLICATION_CREATE')")
    @Operation(
            summary = "Enviar postulacion a Innovation Challenge con documento de propuesta",
            description = "Registra una postulacion para una edicion abierta de Innovation Challenge. Si la edicion tiene un solo reto OPEN, el backend lo resuelve automaticamente; si tiene varios retos OPEN, el request debe enviar challengeId para indicar a que reto postula."
    )
    public ResponseEntity<ApiResponse<ProjectApplicationResponse>> createInnovationChallenge(
            @PathVariable UUID editionId,
            @Valid @RequestPart("application") CreateInnovationChallengeApplicationRequest request,
            @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        var result = createProjectApplicationUseCase.create(ApplicationRestMapper.toCommand(request, editionId, file, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ApplicationRestMapper.toResponse(result)));
    }
}
