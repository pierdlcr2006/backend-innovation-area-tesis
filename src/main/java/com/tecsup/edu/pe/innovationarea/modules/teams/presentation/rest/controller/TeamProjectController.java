package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.GetTeamUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.LinkTeamProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.UnlinkTeamProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.LinkTeamProjectRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamProjectResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.mapper.TeamRestMapper;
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
@RequestMapping("/v1/teams/{teamId:[0-9a-fA-F\\-]{36}}/projects")
@Tag(name = "Team Projects", description = "Association between collaboration teams and innovation projects.")
public class TeamProjectController {

    private final GetTeamUseCase getTeamUseCase;
    private final LinkTeamProjectUseCase linkTeamProjectUseCase;
    private final UnlinkTeamProjectUseCase unlinkTeamProjectUseCase;

    public TeamProjectController(GetTeamUseCase getTeamUseCase, LinkTeamProjectUseCase linkTeamProjectUseCase, UnlinkTeamProjectUseCase unlinkTeamProjectUseCase) {
        this.getTeamUseCase = getTeamUseCase;
        this.linkTeamProjectUseCase = linkTeamProjectUseCase;
        this.unlinkTeamProjectUseCase = unlinkTeamProjectUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('TEAM_READ')")
    @Operation(summary = "List team projects")
    public ResponseEntity<ApiResponse<List<TeamProjectResponse>>> list(@PathVariable UUID teamId) {
        TeamResponse team = TeamRestMapper.toResponse(getTeamUseCase.getById(teamId));
        return ResponseEntity.ok(ApiResponse.ok(team.projects()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('TEAM_PROJECT_LINK')")
    @Operation(summary = "Link project to team")
    public ResponseEntity<ApiResponse<TeamResponse>> link(@PathVariable UUID teamId, @Valid @RequestBody LinkTeamProjectRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = linkTeamProjectUseCase.linkProject(TeamRestMapper.toCommand(teamId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result)));
    }

    @DeleteMapping("/{projectId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('TEAM_PROJECT_LINK')")
    @Operation(summary = "Unlink project from team")
    public ResponseEntity<ApiResponse<TeamResponse>> unlink(@PathVariable UUID teamId, @PathVariable UUID projectId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = unlinkTeamProjectUseCase.unlinkProject(TeamRestMapper.toUnlinkCommand(teamId, projectId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result)));
    }
}
