package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AddMentorFeedbackUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectMentoringUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ManageMentorFeedbackUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AddProjectCommentRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectCommentResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectMentoringResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/mentoring")
@Tag(name = "Seguimiento de mentoría", description = "Vista de seguimiento y feedback de los mentores del proyecto.")
public class ProjectMentoringController {

    private final GetProjectMentoringUseCase getMentoring;
    private final AddMentorFeedbackUseCase addFeedback;
    private final ManageMentorFeedbackUseCase manageFeedback;

    public ProjectMentoringController(GetProjectMentoringUseCase getMentoring, AddMentorFeedbackUseCase addFeedback,
                                      ManageMentorFeedbackUseCase manageFeedback) {
        this.getMentoring = getMentoring;
        this.addFeedback = addFeedback;
        this.manageFeedback = manageFeedback;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canViewMentoring(#projectId, authentication)")
    @Operation(summary = "Consultar seguimiento de mentoría", description = "Devuelve el estado, los mentores activos, el cronograma y únicamente los comentarios clasificados como feedback. Puede consultarlo un integrante activo o un coordinador.")
    public ResponseEntity<ApiResponse<ProjectMentoringResponse>> get(@PathVariable UUID projectId) {
        var result = getMentoring.get(projectId);
        var response = new ProjectMentoringResponse(result.projectId(), result.projectName(), result.status(),
                result.mentors().stream().map(ProjectRestMapper::toResponse).toList(),
                result.stages().stream().map(ProjectRestMapper::toResponse).toList(),
                result.feedback().stream().map(ProjectRestMapper::toResponse).toList(), result.updatedAt());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/feedback")
    @PreAuthorize("hasAuthority('PROJECT_COMMENT_CREATE') and @projectAccess.isMentor(#projectId, authentication)")
    @Operation(summary = "Registrar feedback del mentor", description = "Solo un mentor activo del proyecto puede registrar feedback. El comentario queda clasificado y aparece en el seguimiento y en el historial del proyecto. Se notifica a integrantes activos del proyecto y de sus equipos vinculados, sin duplicados y excluyendo al autor.")
    public ResponseEntity<ApiResponse<ProjectCommentResponse>> add(@PathVariable UUID projectId,
            @Valid @RequestBody AddProjectCommentRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = addFeedback.add(ProjectRestMapper.toCommand(projectId, request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }

    @PatchMapping("/feedback/{feedbackId}")
    @PreAuthorize("hasAuthority('PROJECT_COMMENT_CREATE') and @projectAccess.isMentor(#projectId, authentication)")
    @Operation(summary = "Editar mi feedback de mentoría", description = "Solo el mentor activo autor puede editar su feedback. No hay límite temporal: se informa editedAt para que la interfaz muestre la marca «editado». El registro original conserva createdAt.")
    public ResponseEntity<ApiResponse<ProjectCommentResponse>> edit(@PathVariable UUID projectId,
            @PathVariable UUID feedbackId, @Valid @RequestBody AddProjectCommentRequest request,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(
                manageFeedback.edit(projectId, feedbackId, actor.id(), request.content()))));
    }

    @DeleteMapping("/feedback/{feedbackId}")
    @PreAuthorize("hasAuthority('PROJECT_COMMENT_CREATE') and @projectAccess.isMentor(#projectId, authentication)")
    @Operation(summary = "Retirar mi feedback de mentoría", description = "Solo el mentor activo autor puede retirarlo. La eliminación es lógica y se registra en la auditoría; deja de aparecer en el detalle y en el seguimiento.")
    public ResponseEntity<Void> delete(@PathVariable UUID projectId, @PathVariable UUID feedbackId,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        manageFeedback.delete(projectId, feedbackId, actor.id());
        return ResponseEntity.noContent().build();
    }
}
