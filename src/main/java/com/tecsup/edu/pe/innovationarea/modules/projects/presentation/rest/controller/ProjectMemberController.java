package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AddProjectMemberUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.RemoveProjectMemberUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AddProjectMemberRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectMemberResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/members")
@Tag(name = "Project Teams", description = "Project team, owners, mentors and reviewers management.")
public class ProjectMemberController {

    private final GetProjectUseCase getProjectUseCase;
    private final AddProjectMemberUseCase addProjectMemberUseCase;
    private final RemoveProjectMemberUseCase removeProjectMemberUseCase;

    public ProjectMemberController(GetProjectUseCase getProjectUseCase, AddProjectMemberUseCase addProjectMemberUseCase, RemoveProjectMemberUseCase removeProjectMemberUseCase) {
        this.getProjectUseCase = getProjectUseCase;
        this.addProjectMemberUseCase = addProjectMemberUseCase;
        this.removeProjectMemberUseCase = removeProjectMemberUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canViewProject(#projectId, authentication)")
    @Operation(summary = "List project members")
    public ResponseEntity<ApiResponse<List<ProjectMemberResponse>>> list(@PathVariable UUID projectId) {
        ProjectResponse project = ProjectRestMapper.toResponse(getProjectUseCase.getById(projectId));
        return ResponseEntity.ok(ApiResponse.ok(project.members()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PROJECT_MEMBER_MANAGE')")
    @Operation(summary = "Add member to project")
    public ResponseEntity<ApiResponse<ProjectResponse>> add(@PathVariable UUID projectId, @Valid @RequestBody AddProjectMemberRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = addProjectMemberUseCase.addMember(ProjectRestMapper.toCommand(projectId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }

    @DeleteMapping("/{userId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('PROJECT_MEMBER_MANAGE')")
    @Operation(summary = "Remove member from project")
    public ResponseEntity<ApiResponse<ProjectResponse>> remove(@PathVariable UUID projectId, @PathVariable UUID userId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = removeProjectMemberUseCase.removeMember(ProjectRestMapper.toRemoveMemberCommand(projectId, userId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }
}
