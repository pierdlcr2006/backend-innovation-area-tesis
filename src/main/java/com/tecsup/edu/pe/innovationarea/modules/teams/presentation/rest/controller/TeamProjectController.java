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
@Tag(name = "Proyectos de equipos", description = "Vinculación entre equipos de colaboración y proyectos de innovación.")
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
    @PreAuthorize("hasAuthority('TEAM_READ') and @teamTeacherAccess.canViewTeam(#teamId, authentication)")
    @Operation(summary = "Listar proyectos vinculados al equipo",
            description = "Devuelve los proyectos asociados al equipo. El docente debe ser integrante activo del equipo o mentor activo de un proyecto vinculado.")
    public ResponseEntity<ApiResponse<List<TeamProjectResponse>>> list(@PathVariable UUID teamId) {
        var projects = getTeamUseCase.getById(teamId).projects().stream().map(TeamRestMapper::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(projects));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('TEAM_PROJECT_LINK')")
    @Operation(summary = "Vincular proyecto al equipo")
    public ResponseEntity<ApiResponse<TeamResponse>> link(@PathVariable UUID teamId, @Valid @RequestBody LinkTeamProjectRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = linkTeamProjectUseCase.linkProject(TeamRestMapper.toCommand(teamId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result, actor.id())));
    }

    @DeleteMapping("/{projectId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('TEAM_PROJECT_LINK')")
    @Operation(summary = "Desvincular proyecto del equipo")
    public ResponseEntity<ApiResponse<TeamResponse>> unlink(@PathVariable UUID teamId, @PathVariable UUID projectId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = unlinkTeamProjectUseCase.unlinkProject(TeamRestMapper.toUnlinkCommand(teamId, projectId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result, actor.id())));
    }
}
