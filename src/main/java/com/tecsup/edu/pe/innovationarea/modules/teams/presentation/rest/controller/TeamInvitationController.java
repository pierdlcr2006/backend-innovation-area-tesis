package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.query.SearchTeamInvitationCandidatesQuery;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.AcceptTeamInvitationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.BulkInviteTeamMembersUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.CancelTeamInvitationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.InviteTeamMemberUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.ListTeamInvitationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.RejectTeamInvitationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.SearchTeamInvitationCandidatesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.SuggestTeamMembersUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.BulkInviteTeamMembersRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.InviteTeamMemberRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.BulkTeamInvitationResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamInvitationCandidateResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamInvitationResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamGroupingCandidateResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.mapper.TeamRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/teams")
@Tag(name = "Invitaciones a equipos", description = "Busqueda de candidatos y ciclo de vida de invitaciones.")
public class TeamInvitationController {

    private final ListTeamInvitationsUseCase listTeamInvitationsUseCase;
    private final InviteTeamMemberUseCase inviteTeamMemberUseCase;
    private final BulkInviteTeamMembersUseCase bulkInviteTeamMembersUseCase;
    private final SearchTeamInvitationCandidatesUseCase searchTeamInvitationCandidatesUseCase;
    private final AcceptTeamInvitationUseCase acceptTeamInvitationUseCase;
    private final RejectTeamInvitationUseCase rejectTeamInvitationUseCase;
    private final CancelTeamInvitationUseCase cancelTeamInvitationUseCase;
    private final SuggestTeamMembersUseCase suggestTeamMembersUseCase;

    public TeamInvitationController(ListTeamInvitationsUseCase listTeamInvitationsUseCase, InviteTeamMemberUseCase inviteTeamMemberUseCase, BulkInviteTeamMembersUseCase bulkInviteTeamMembersUseCase, SearchTeamInvitationCandidatesUseCase searchTeamInvitationCandidatesUseCase, AcceptTeamInvitationUseCase acceptTeamInvitationUseCase, RejectTeamInvitationUseCase rejectTeamInvitationUseCase, CancelTeamInvitationUseCase cancelTeamInvitationUseCase, SuggestTeamMembersUseCase suggestTeamMembersUseCase) {
        this.listTeamInvitationsUseCase = listTeamInvitationsUseCase;
        this.inviteTeamMemberUseCase = inviteTeamMemberUseCase;
        this.bulkInviteTeamMembersUseCase = bulkInviteTeamMembersUseCase;
        this.searchTeamInvitationCandidatesUseCase = searchTeamInvitationCandidatesUseCase;
        this.acceptTeamInvitationUseCase = acceptTeamInvitationUseCase;
        this.rejectTeamInvitationUseCase = rejectTeamInvitationUseCase;
        this.cancelTeamInvitationUseCase = cancelTeamInvitationUseCase;
        this.suggestTeamMembersUseCase = suggestTeamMembersUseCase;
    }

    @GetMapping("/{teamId:[0-9a-fA-F\\-]{36}}/invitations")
    @PreAuthorize("hasAuthority('TEAM_READ')")
    @Operation(summary = "Listar invitaciones de un equipo",
            description = "Muestra invitaciones pendientes y resueltas con su fecha de vencimiento y respuesta.")
    public ResponseEntity<ApiResponse<List<TeamInvitationResponse>>> list(@PathVariable UUID teamId,
                                                                          @AuthenticationPrincipal AuthenticatedUser actor) {
        var invitations = listTeamInvitationsUseCase.list(teamId, actor.id()).stream()
                .map(TeamRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(invitations));
    }

    @GetMapping("/{teamId:[0-9a-fA-F\\-]{36}}/invitation-candidates")
    @PreAuthorize("hasAuthority('TEAM_INVITE')")
    @Operation(summary = "Buscar estudiantes para invitar",
            description = "Filtra usuarios activos que aun no son integrantes del equipo, con datos utiles para la seleccion en interfaz.")
    public ResponseEntity<ApiResponse<PageResponse<TeamInvitationCandidateResponse>>> searchCandidates(
            @PathVariable UUID teamId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) String campusCode,
            @RequestParam(required = false) String careerCode,
            @RequestParam(required = false) String areaCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "fullName,asc") String sort,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        var result = searchTeamInvitationCandidatesUseCase.search(new SearchTeamInvitationCandidatesQuery(teamId,
                actor.id(), search, userType, campusCode, careerCode, areaCode, page, size, sort));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toInvitationCandidateResponse(result)));
    }

    @GetMapping("/{teamId:[0-9a-fA-F\\-]{36}}/grouping-suggestions")
    @PreAuthorize("hasAuthority('TEAM_INVITE')")
    @Operation(summary = "Sugerir estudiantes para agrupar",
            description = "Ordena estudiantes activos no integrantes ni invitados pendientes por afinidad: misma sede 50 puntos, misma carrera del propietario que consulta 30 (o careerCode si se indica) y área indicada 20. Solo el propietario puede consultarlos. No crea invitaciones automáticamente.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Candidatos ordenados por afinidad"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Limite fuera de rango"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Solo el propietario puede consultar"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Equipo no encontrado")
    })
    public ResponseEntity<ApiResponse<List<TeamGroupingCandidateResponse>>> suggest(
            @PathVariable UUID teamId,
            @RequestParam(required = false) String careerCode,
            @RequestParam(required = false) String areaCode,
            @RequestParam(defaultValue = "20") int limit,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = suggestTeamMembersUseCase.suggest(teamId, actor.id(), careerCode, areaCode, limit).stream()
                .map(candidate -> new TeamGroupingCandidateResponse(candidate.userId(), candidate.fullName(),
                        candidate.institutionalEmail(), candidate.campusCode(), candidate.careerCode(),
                        candidate.areaCode(), candidate.photoUrl(), candidate.affinityScore()))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping("/{teamId:[0-9a-fA-F\\-]{36}}/invitations")
    @PreAuthorize("hasAuthority('TEAM_INVITE')")
    @Operation(summary = "Invitar integrante al equipo",
            description = "Crea una invitación con rol, mensaje y vencimiento. El usuario no es integrante activo hasta que acepta. La notificación TEAM_INVITATION contiene el identificador de esta invitación en referenceId para aceptar o rechazar sin consultar invitaciones ajenas.")
    public ResponseEntity<ApiResponse<TeamResponse>> invite(@PathVariable UUID teamId, @Valid @RequestBody InviteTeamMemberRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = inviteTeamMemberUseCase.invite(TeamRestMapper.toCommand(teamId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result, actor.id())));
    }

    @PostMapping("/{teamId:[0-9a-fA-F\\-]{36}}/invitations/bulk")
    @PreAuthorize("hasAuthority('TEAM_INVITE')")
    @Operation(summary = "Invitar varios integrantes",
            description = "Registra invitaciones en lote, devuelve el resultado de cada candidato y permite solicitar un aviso al correo institucional con sendEmail.")
    public ResponseEntity<ApiResponse<BulkTeamInvitationResponse>> bulkInvite(@PathVariable UUID teamId, @Valid @RequestBody BulkInviteTeamMembersRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = bulkInviteTeamMembersUseCase.invite(TeamRestMapper.toCommand(teamId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result)));
    }

    @PostMapping("/invitations/{invitationId:[0-9a-fA-F\\-]{36}}/accept")
    @PreAuthorize("hasAuthority('TEAM_INVITATION_RESPOND')")
    @Operation(summary = "Aceptar invitación al equipo", description = "El usuario invitado acepta usando el identificador recibido como referenceId en la notificación TEAM_INVITATION. Si el rol es MENTOR, también queda como mentor activo del único proyecto activo vinculado al equipo; la operación completa se revierte si el proyecto o el docente no son válidos.")
    public ResponseEntity<ApiResponse<TeamResponse>> accept(@PathVariable UUID invitationId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = acceptTeamInvitationUseCase.accept(TeamRestMapper.toRespondCommand(invitationId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result, actor.id())));
    }

    @PostMapping("/invitations/{invitationId:[0-9a-fA-F\\-]{36}}/reject")
    @PreAuthorize("hasAuthority('TEAM_INVITATION_RESPOND')")
    @Operation(summary = "Rechazar invitación al equipo", description = "El usuario invitado rechaza usando el identificador recibido como referenceId en la notificación TEAM_INVITATION.")
    public ResponseEntity<ApiResponse<TeamResponse>> reject(@PathVariable UUID invitationId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = rejectTeamInvitationUseCase.reject(TeamRestMapper.toRespondCommand(invitationId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result, actor.id())));
    }

    @PostMapping("/{teamId:[0-9a-fA-F\\-]{36}}/invitations/{invitationId:[0-9a-fA-F\\-]{36}}/cancel")
    @PreAuthorize("hasAuthority('TEAM_INVITE')")
    @Operation(summary = "Cancelar invitacion pendiente")
    public ResponseEntity<ApiResponse<TeamResponse>> cancel(@PathVariable UUID teamId, @PathVariable UUID invitationId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = cancelTeamInvitationUseCase.cancel(TeamRestMapper.toCancelCommand(teamId, invitationId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result, actor.id())));
    }
}
