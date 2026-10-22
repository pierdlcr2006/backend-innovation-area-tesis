package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.ChangeTeamMemberRoleUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.LeaveTeamUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.ListTeamMembersUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.RemoveTeamMemberUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.ChangeTeamMemberRoleRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamMemberResponse;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/teams/{teamId:[0-9a-fA-F\\-]{36}}")
@Tag(name = "Integrantes de equipos", description = "Consulta y gestión de integrantes, roles internos y propietarios de equipos.")
public class TeamMemberController {

    private final ListTeamMembersUseCase listTeamMembersUseCase;
    private final RemoveTeamMemberUseCase removeTeamMemberUseCase;
    private final LeaveTeamUseCase leaveTeamUseCase;
    private final ChangeTeamMemberRoleUseCase changeTeamMemberRoleUseCase;

    public TeamMemberController(ListTeamMembersUseCase listTeamMembersUseCase, RemoveTeamMemberUseCase removeTeamMemberUseCase, LeaveTeamUseCase leaveTeamUseCase, ChangeTeamMemberRoleUseCase changeTeamMemberRoleUseCase) {
        this.listTeamMembersUseCase = listTeamMembersUseCase;
        this.removeTeamMemberUseCase = removeTeamMemberUseCase;
        this.leaveTeamUseCase = leaveTeamUseCase;
        this.changeTeamMemberRoleUseCase = changeTeamMemberRoleUseCase;
    }

    @GetMapping("/members")
    @PreAuthorize("hasAuthority('TEAM_READ') and @teamTeacherAccess.canViewTeam(#teamId, authentication)")
    @Operation(summary = "Listar integrantes del equipo",
            description = "Devuelve los integrantes del equipo. El docente debe ser integrante activo del equipo o mentor activo de un proyecto vinculado.")
    public ResponseEntity<ApiResponse<List<TeamMemberResponse>>> list(@PathVariable UUID teamId) {
        var members = listTeamMembersUseCase.list(teamId).stream()
                .map(TeamRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(members));
    }

    @DeleteMapping("/members/{userId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('TEAM_MEMBER_MANAGE')")
    @Operation(summary = "Retirar integrante del equipo")
    public ResponseEntity<ApiResponse<TeamResponse>> remove(@PathVariable UUID teamId, @PathVariable UUID userId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = removeTeamMemberUseCase.removeMember(TeamRestMapper.toRemoveMemberCommand(teamId, userId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result, actor.id())));
    }

    @PostMapping("/leave")
    @PreAuthorize("hasAuthority('TEAM_MEMBER_MANAGE')")
    @Operation(summary = "Salir del equipo")
    public ResponseEntity<ApiResponse<TeamResponse>> leave(@PathVariable UUID teamId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = leaveTeamUseCase.leave(TeamRestMapper.toLeaveCommand(teamId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result, actor.id())));
    }

    @PatchMapping("/members/{userId:[0-9a-fA-F\\-]{36}}/role")
    @PreAuthorize("hasAuthority('TEAM_ROLE_ASSIGN')")
    @Operation(summary = "Cambiar rol interno de un integrante")
    public ResponseEntity<ApiResponse<TeamResponse>> changeRole(@PathVariable UUID teamId, @PathVariable UUID userId, @Valid @RequestBody ChangeTeamMemberRoleRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = changeTeamMemberRoleUseCase.changeRole(TeamRestMapper.toCommand(teamId, userId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result, actor.id())));
    }
}
