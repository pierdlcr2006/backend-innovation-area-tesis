package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.CreateTeamUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.DeleteTeamUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.GetTeamUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.SearchTeamsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.UpdateTeamUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.CreateTeamRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.UpdateTeamRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.mapper.TeamRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/teams")
@Tag(name = "Equipos", description = "Gestion de equipos, integrantes y colaboracion institucional.")
public class TeamController {

    private final CreateTeamUseCase createTeamUseCase;
    private final UpdateTeamUseCase updateTeamUseCase;
    private final DeleteTeamUseCase deleteTeamUseCase;
    private final GetTeamUseCase getTeamUseCase;
    private final SearchTeamsUseCase searchTeamsUseCase;

    public TeamController(CreateTeamUseCase createTeamUseCase, UpdateTeamUseCase updateTeamUseCase, DeleteTeamUseCase deleteTeamUseCase, GetTeamUseCase getTeamUseCase, SearchTeamsUseCase searchTeamsUseCase) {
        this.createTeamUseCase = createTeamUseCase;
        this.updateTeamUseCase = updateTeamUseCase;
        this.deleteTeamUseCase = deleteTeamUseCase;
        this.getTeamUseCase = getTeamUseCase;
        this.searchTeamsUseCase = searchTeamsUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('TEAM_READ') and @teamTeacherAccess.canSearch(#projectId, #memberId, authentication)")
    @Operation(summary = "Buscar equipos",
            description = "Devuelve equipos paginados y filtrables por texto, sede, estado, integrante, proyecto y etiqueta. El docente solo puede buscar sus propios equipos (memberId igual a su usuario) o los vinculados a un proyecto donde sea mentor activo (projectId obligatorio).")
    public ResponseEntity<ApiResponse<PageResponse<TeamSummaryResponse>>> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String campusCode,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) UUID memberId,
            @RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort
    ) {
        var result = searchTeamsUseCase.search(TeamRestMapper.toQuery(search, campusCode, status, memberId, projectId, tag, page, size, sort));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('TEAM_CREATE')")
    @Operation(summary = "Crear equipo de colaboracion",
            description = "Crea un equipo independiente con el usuario autenticado como propietario. Para vincularlo a una propuesta usa POST /v1/applications/{applicationId}/team.")
    public ResponseEntity<ApiResponse<TeamResponse>> create(@Valid @RequestBody CreateTeamRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createTeamUseCase.create(TeamRestMapper.toCommand(request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(TeamRestMapper.toResponse(result, actor.id())));
    }

    @GetMapping("/{teamId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('TEAM_READ') and @teamTeacherAccess.canViewTeam(#teamId, authentication)")
    @Operation(summary = "Ver detalle de equipo",
            description = "Devuelve datos del equipo, integrantes y proyectos vinculados. Un docente puede consultar un equipo del que sea integrante activo o mentor activo de un proyecto vinculado. Las invitaciones de terceros solo son visibles para propietarios y copropietarios; cada invitado ve únicamente la suya.")
    public ResponseEntity<ApiResponse<TeamResponse>> getById(@PathVariable UUID teamId,
                                                              @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = getTeamUseCase.getById(teamId);
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result, actor.id())));
    }

    @PutMapping("/{teamId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('TEAM_UPDATE')")
    @Operation(summary = "Modificar equipo",
            description = "Actualiza nombre, descripcion, sede y etiquetas del equipo si el usuario tiene permisos.")
    public ResponseEntity<ApiResponse<TeamResponse>> update(@PathVariable UUID teamId, @Valid @RequestBody UpdateTeamRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = updateTeamUseCase.update(TeamRestMapper.toCommand(teamId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result, actor.id())));
    }

    @DeleteMapping("/{teamId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('TEAM_DELETE')")
    @Operation(summary = "Archivar equipo",
            description = "Realiza borrado logico: conserva historial y desactiva integrantes sin eliminar registros.")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID teamId, @AuthenticationPrincipal AuthenticatedUser actor) {
        deleteTeamUseCase.delete(TeamRestMapper.toDeleteCommand(teamId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
