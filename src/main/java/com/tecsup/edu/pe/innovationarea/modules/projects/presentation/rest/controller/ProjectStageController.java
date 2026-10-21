package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AddProjectStageUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.CompleteProjectStageUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AddProjectStageRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectStageResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/stages")
@Tag(name = "Cronograma de proyectos", description = "Hitos del proyecto, sus fechas y su avance.")
public class ProjectStageController {

    private final GetProjectUseCase getProjectUseCase;
    private final AddProjectStageUseCase addProjectStageUseCase;
    private final CompleteProjectStageUseCase completeProjectStageUseCase;

    public ProjectStageController(GetProjectUseCase getProjectUseCase, AddProjectStageUseCase addProjectStageUseCase, CompleteProjectStageUseCase completeProjectStageUseCase) {
        this.getProjectUseCase = getProjectUseCase;
        this.addProjectStageUseCase = addProjectStageUseCase;
        this.completeProjectStageUseCase = completeProjectStageUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canViewProject(#projectId, authentication)")
    @Operation(summary = "Listar hitos", description = "Devuelve los hitos ordenados por el índice del cronograma.")
    public ResponseEntity<ApiResponse<List<ProjectStageResponse>>> list(@PathVariable UUID projectId) {
        ProjectResponse project = ProjectRestMapper.toResponse(getProjectUseCase.getById(projectId));
        var stages = project.stages().stream()
                .sorted(Comparator.comparingInt(ProjectStageResponse::orderIndex))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(stages));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PROJECT_UPDATE') and !hasRole('TEACHER') and @projectAccess.canEdit(#projectId, authentication)")
    @Operation(summary = "Agregar hito", description = "Registra un hito con fechas dentro del rango del proyecto y un índice de orden único.")
    public ResponseEntity<ApiResponse<ProjectResponse>> add(@PathVariable UUID projectId, @Valid @RequestBody AddProjectStageRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = addProjectStageUseCase.addStage(ProjectRestMapper.toCommand(projectId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }

    @PatchMapping("/{stageId:[0-9a-fA-F\\-]{36}}/complete")
    @PreAuthorize("@projectAccess.canCompleteStage(#projectId, authentication)")
    @Operation(summary = "Completar hito", description = "El propietario, coordinador o mentor activo con el permiso PROJECT_STAGE_COMPLETE marca un hito pendiente como completado. Registra el actor y el evento en la línea de tiempo; no crea un estado de validación adicional.")
    public ResponseEntity<ApiResponse<ProjectResponse>> complete(@PathVariable UUID projectId, @PathVariable UUID stageId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = completeProjectStageUseCase.completeStage(ProjectRestMapper.toCompleteStageCommand(projectId, stageId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }
}
