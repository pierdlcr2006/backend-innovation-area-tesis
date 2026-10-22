package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.ListTeamActivityUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamActivityResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamActivityResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.mapper.TeamRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/teams/{teamId:[0-9a-fA-F\\-]{36}}")
@Tag(name = "Actividad de equipos", description = "Historial por integrante y linea de tiempo de acciones del equipo.")
public class TeamActivityController {

    private final ListTeamActivityUseCase listTeamActivityUseCase;

    public TeamActivityController(ListTeamActivityUseCase listTeamActivityUseCase) {
        this.listTeamActivityUseCase = listTeamActivityUseCase;
    }

    @GetMapping("/activity")
    @PreAuthorize("hasAnyAuthority('TEAM_READ','TEAM_ACTIVITY_READ')")
    @Operation(summary = "Listar actividad del equipo",
            description = "Devuelve acciones del equipo con actor, usuario afectado, tipo y fecha; para paginar usa /timeline. Disponible para integrantes historicos, mentores activos de proyectos vinculados y administradores.")
    public ResponseEntity<ApiResponse<List<TeamActivityResponse>>> activity(@PathVariable UUID teamId,
                                                                             @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = listTeamActivityUseCase.listActivity(teamId, actor.id(), canReadAll(actor)).stream()
                .map(TeamRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/timeline")
    @PreAuthorize("hasAnyAuthority('TEAM_READ','TEAM_ACTIVITY_READ')")
    @Operation(summary = "Ver linea de tiempo del equipo",
            description = "Lista eventos ordenados del mas reciente al mas antiguo. Permite filtrar por tipo y paginar; incluye actor y usuario afectado. Disponible para integrantes historicos, mentores activos de proyectos vinculados y administradores; los integrantes historicos pueden consultar equipos archivados.")
    public ResponseEntity<ApiResponse<PageResponse<TeamActivityResponse>>> timeline(
            @PathVariable UUID teamId,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(toPage(listTeamActivityUseCase.search(teamId, actor.id(),
                canReadAll(actor), null, type, page, size))));
    }

    @GetMapping("/members/{userId:[0-9a-fA-F\\-]{36}}/history")
    @PreAuthorize("hasAnyAuthority('TEAM_READ','TEAM_ACTIVITY_READ')")
    @Operation(summary = "Ver historial de un integrante",
            description = "Muestra invitaciones, aceptaciones, cambios de rol, salidas y otras acciones donde el usuario fue actor o afectado dentro del equipo.")
    public ResponseEntity<ApiResponse<PageResponse<TeamActivityResponse>>> memberHistory(
            @PathVariable UUID teamId,
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.ok(ApiResponse.ok(toPage(listTeamActivityUseCase.search(teamId, actor.id(),
                canReadAll(actor), userId, null, page, size))));
    }

    private boolean canReadAll(AuthenticatedUser actor) {
        return actor.roles().stream().anyMatch(role -> java.util.Set.of(
                "SUPER_ADMIN", "ADMIN", "INNOVATION_ADMIN", "INNOVATION_COORDINATOR").contains(role));
    }

    private PageResponse<TeamActivityResponse> toPage(PagedResult<TeamActivityResult> result) {
        return new PageResponse<>(result.content().stream().map(TeamRestMapper::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages(), result.first(), result.last());
    }
}
