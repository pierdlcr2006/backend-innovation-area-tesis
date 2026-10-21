package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AddProjectKpiUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AddProjectKpiRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectKpiResponse;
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

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/kpis")
@Tag(name = "Project KPIs", description = "Project key performance indicators and institutional metrics.")
public class ProjectKpiController {

    private final GetProjectUseCase getProjectUseCase;
    private final AddProjectKpiUseCase addProjectKpiUseCase;

    public ProjectKpiController(GetProjectUseCase getProjectUseCase, AddProjectKpiUseCase addProjectKpiUseCase) {
        this.getProjectUseCase = getProjectUseCase;
        this.addProjectKpiUseCase = addProjectKpiUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('PROJECT_READ','PROJECT_KPI_READ') and @projectAccess.canViewProject(#projectId, authentication)")
    @Operation(summary = "List project KPIs")
    public ResponseEntity<ApiResponse<List<ProjectKpiResponse>>> list(@PathVariable UUID projectId) {
        ProjectResponse project = ProjectRestMapper.toResponse(getProjectUseCase.getById(projectId));
        var kpis = project.kpis().stream()
                .sorted(Comparator.comparing(ProjectKpiResponse::measuredAt).reversed())
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(kpis));
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('PROJECT_KPI_MANAGE','PROJECT_UPDATE') and !hasRole('TEACHER')")
    @Operation(summary = "Record project KPI")
    public ResponseEntity<ApiResponse<ProjectResponse>> add(@PathVariable UUID projectId, @Valid @RequestBody AddProjectKpiRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = addProjectKpiUseCase.addKpi(ProjectRestMapper.toCommand(projectId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }
}
