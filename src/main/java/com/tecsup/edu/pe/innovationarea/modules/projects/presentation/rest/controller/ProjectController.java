package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ChangeProjectStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.CreateProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.DeleteProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.SearchProjectsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.UpdateProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.ChangeProjectStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.CreateProjectRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.UpdateProjectRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/v1/projects")
@Tag(name = "Innovation Projects", description = "Project registration, lifecycle, roadmap foundation and institutional innovation tracking.")
public class ProjectController {

    private final CreateProjectUseCase createProjectUseCase;
    private final UpdateProjectUseCase updateProjectUseCase;
    private final DeleteProjectUseCase deleteProjectUseCase;
    private final ChangeProjectStatusUseCase changeProjectStatusUseCase;
    private final GetProjectUseCase getProjectUseCase;
    private final SearchProjectsUseCase searchProjectsUseCase;

    public ProjectController(CreateProjectUseCase createProjectUseCase, UpdateProjectUseCase updateProjectUseCase, DeleteProjectUseCase deleteProjectUseCase, ChangeProjectStatusUseCase changeProjectStatusUseCase, GetProjectUseCase getProjectUseCase, SearchProjectsUseCase searchProjectsUseCase) {
        this.createProjectUseCase = createProjectUseCase;
        this.updateProjectUseCase = updateProjectUseCase;
        this.deleteProjectUseCase = deleteProjectUseCase;
        this.changeProjectStatusUseCase = changeProjectStatusUseCase;
        this.getProjectUseCase = getProjectUseCase;
        this.searchProjectsUseCase = searchProjectsUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ')")
    @Operation(summary = "Search projects with advanced filters and pagination")
    public ResponseEntity<ApiResponse<PageResponse<ProjectSummaryResponse>>> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String innovationLineCode,
            @RequestParam(required = false) String campusCode,
            @RequestParam(required = false) String careerCode,
            @RequestParam(required = false) UUID ownerId,
            @RequestParam(required = false) UUID memberId,
            @RequestParam(required = false) UUID mentorId,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endTo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableOn,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort
    ) {
        var result = searchProjectsUseCase.search(ProjectRestMapper.toQuery(search, status, innovationLineCode, campusCode, careerCode, ownerId, memberId, mentorId, tag, startFrom, endTo, availableOn, createdFrom, createdTo, page, size, sort));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PROJECT_CREATE')")
    @Operation(summary = "Create innovation project")
    public ResponseEntity<ApiResponse<ProjectResponse>> create(@Valid @RequestBody CreateProjectRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createProjectUseCase.create(ProjectRestMapper.toCommand(request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }

    @GetMapping("/{projectId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('PROJECT_READ')")
    @Operation(summary = "Get project by id")
    public ResponseEntity<ApiResponse<ProjectResponse>> getById(@PathVariable UUID projectId) {
        var result = getProjectUseCase.getById(projectId);
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }

    @PutMapping("/{projectId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('PROJECT_UPDATE')")
    @Operation(summary = "Update project")
    public ResponseEntity<ApiResponse<ProjectResponse>> update(@PathVariable UUID projectId, @Valid @RequestBody UpdateProjectRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = updateProjectUseCase.update(ProjectRestMapper.toCommand(projectId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }

    @DeleteMapping("/{projectId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('PROJECT_DELETE')")
    @Operation(summary = "Logically delete project")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID projectId, @AuthenticationPrincipal AuthenticatedUser actor) {
        deleteProjectUseCase.delete(ProjectRestMapper.toDeleteCommand(projectId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PatchMapping("/{projectId:[0-9a-fA-F\\-]{36}}/status")
    @PreAuthorize("hasAnyAuthority('PROJECT_SUBMIT','PROJECT_REVIEW','PROJECT_APPROVE','PROJECT_REJECT','PROJECT_ARCHIVE','PROJECT_UPDATE')")
    @Operation(summary = "Change project status")
    public ResponseEntity<ApiResponse<ProjectResponse>> changeStatus(@PathVariable UUID projectId, @Valid @RequestBody ChangeProjectStatusRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = changeProjectStatusUseCase.changeStatus(ProjectRestMapper.toCommand(projectId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }
}
