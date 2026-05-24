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
@Tag(name = "Project Comments", description = "Project discussion and institutional traceability comments.")
public class ProjectCommentController {

    private final GetProjectUseCase getProjectUseCase;
    private final AddProjectCommentUseCase addProjectCommentUseCase;

    public ProjectCommentController(GetProjectUseCase getProjectUseCase, AddProjectCommentUseCase addProjectCommentUseCase) {
        this.getProjectUseCase = getProjectUseCase;
        this.addProjectCommentUseCase = addProjectCommentUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ')")
    @Operation(summary = "List project comments")
    public ResponseEntity<ApiResponse<List<ProjectCommentResponse>>> list(@PathVariable UUID projectId) {
        ProjectResponse project = ProjectRestMapper.toResponse(getProjectUseCase.getById(projectId));
        return ResponseEntity.ok(ApiResponse.ok(project.comments()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PROJECT_COMMENT_CREATE')")
    @Operation(summary = "Add project comment")
    public ResponseEntity<ApiResponse<ProjectResponse>> add(@PathVariable UUID projectId, @Valid @RequestBody AddProjectCommentRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = addProjectCommentUseCase.addComment(ProjectRestMapper.toCommand(projectId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }
}
