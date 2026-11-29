package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AddProjectCommentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AddProjectCommentRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectCommentResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/comments")
@Tag(name = "Comentarios de proyectos", description = "Conversación y trazabilidad de comentarios generales y feedback de mentoría.")
public class ProjectCommentController {

    private final GetProjectUseCase getProjectUseCase;
    private final AddProjectCommentUseCase addProjectCommentUseCase;

    public ProjectCommentController(GetProjectUseCase getProjectUseCase, AddProjectCommentUseCase addProjectCommentUseCase) {
        this.getProjectUseCase = getProjectUseCase;
        this.addProjectCommentUseCase = addProjectCommentUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canViewProject(#projectId, authentication)")
    @Operation(summary = "Listar comentarios del proyecto", description = "Incluye el campo kind para diferenciar comentarios generales de feedback registrado por mentores.")
    public ResponseEntity<ApiResponse<List<ProjectCommentResponse>>> list(@PathVariable UUID projectId) {
        ProjectResponse project = ProjectRestMapper.toResponse(getProjectUseCase.getById(projectId));
        return ResponseEntity.ok(ApiResponse.ok(project.comments()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PROJECT_COMMENT_CREATE') and @projectAccess.canViewProject(#projectId, authentication)")
    @Operation(summary = "Agregar comentario general", description = "Registra un comentario de tipo GENERAL. Los mentores que quieran dejar feedback deben usar /mentoring/feedback.")
    public ResponseEntity<ApiResponse<ProjectResponse>> add(@PathVariable UUID projectId, @Valid @RequestBody AddProjectCommentRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = addProjectCommentUseCase.addComment(ProjectRestMapper.toCommand(projectId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }
}
