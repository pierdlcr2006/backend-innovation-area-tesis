package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.EvaluateProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.EvaluateProjectRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectEvaluationResponse;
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
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/evaluations")
@Tag(name = "Evaluaciones de proyectos", description = "Calificaciones y observaciones de evaluación de proyectos.")
public class ProjectEvaluationController {

    private final GetProjectUseCase getProjectUseCase;
    private final EvaluateProjectUseCase evaluateProjectUseCase;

    public ProjectEvaluationController(GetProjectUseCase getProjectUseCase, EvaluateProjectUseCase evaluateProjectUseCase) {
        this.getProjectUseCase = getProjectUseCase;
        this.evaluateProjectUseCase = evaluateProjectUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canViewProject(#projectId, authentication)")
    @Operation(summary = "Listar evaluaciones", description = "Devuelve el historial de calificaciones y observaciones del proyecto.")
    public ResponseEntity<ApiResponse<List<ProjectEvaluationResponse>>> list(@PathVariable UUID projectId) {
        ProjectResponse project = ProjectRestMapper.toResponse(getProjectUseCase.getById(projectId));
        return ResponseEntity.ok(ApiResponse.ok(project.evaluations()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PROJECT_EVALUATE') and !hasRole('TEACHER')")
    @Operation(summary = "Evaluar proyecto", description = "Registra una calificación institucional y sus observaciones. Esta operación no sustituye el feedback de mentoría.")
    public ResponseEntity<ApiResponse<ProjectResponse>> evaluate(@PathVariable UUID projectId, @Valid @RequestBody EvaluateProjectRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = evaluateProjectUseCase.evaluate(ProjectRestMapper.toCommand(projectId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }
}
