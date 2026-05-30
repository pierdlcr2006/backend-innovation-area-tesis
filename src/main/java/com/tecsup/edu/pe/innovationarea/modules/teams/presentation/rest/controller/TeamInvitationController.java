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
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.BulkInviteTeamMembersRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.InviteTeamMemberRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.BulkTeamInvitationResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamInvitationCandidateResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamInvitationResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.mapper.TeamRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/teams")
@Tag(name = "Team Invitations", description = "Team invitation lifecycle and collaboration onboarding.")
public class TeamInvitationController {

    private final ListTeamInvitationsUseCase listTeamInvitationsUseCase;
    private final InviteTeamMemberUseCase inviteTeamMemberUseCase;
    private final BulkInviteTeamMembersUseCase bulkInviteTeamMembersUseCase;
    private final SearchTeamInvitationCandidatesUseCase searchTeamInvitationCandidatesUseCase;
    private final AcceptTeamInvitationUseCase acceptTeamInvitationUseCase;
    private final RejectTeamInvitationUseCase rejectTeamInvitationUseCase;
    private final CancelTeamInvitationUseCase cancelTeamInvitationUseCase;

    public TeamInvitationController(ListTeamInvitationsUseCase listTeamInvitationsUseCase, InviteTeamMemberUseCase inviteTeamMemberUseCase, BulkInviteTeamMembersUseCase bulkInviteTeamMembersUseCase, SearchTeamInvitationCandidatesUseCase searchTeamInvitationCandidatesUseCase, AcceptTeamInvitationUseCase acceptTeamInvitationUseCase, RejectTeamInvitationUseCase rejectTeamInvitationUseCase, CancelTeamInvitationUseCase cancelTeamInvitationUseCase) {
        this.listTeamInvitationsUseCase = listTeamInvitationsUseCase;
        this.inviteTeamMemberUseCase = inviteTeamMemberUseCase;
        this.bulkInviteTeamMembersUseCase = bulkInviteTeamMembersUseCase;
        this.searchTeamInvitationCandidatesUseCase = searchTeamInvitationCandidatesUseCase;
        this.acceptTeamInvitationUseCase = acceptTeamInvitationUseCase;
        this.rejectTeamInvitationUseCase = rejectTeamInvitationUseCase;
        this.cancelTeamInvitationUseCase = cancelTeamInvitationUseCase;
    }

    @GetMapping("/{teamId:[0-9a-fA-F\\-]{36}}/invitations")
    @PreAuthorize("hasAuthority('TEAM_READ')")
    @Operation(summary = "List team invitations")
    public ResponseEntity<ApiResponse<List<TeamInvitationResponse>>> list(@PathVariable UUID teamId) {
        var invitations = listTeamInvitationsUseCase.list(teamId).stream()
                .map(TeamRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(invitations));
    }

    @GetMapping("/{teamId:[0-9a-fA-F\\-]{36}}/invitation-candidates")
    @PreAuthorize("hasAuthority('TEAM_INVITE')")
    @Operation(summary = "Search users available to invite to team")
    public ResponseEntity<ApiResponse<PageResponse<TeamInvitationCandidateResponse>>> searchCandidates(
            @PathVariable UUID teamId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) String campusCode,
            @RequestParam(required = false) String careerCode,
            @RequestParam(required = false) String areaCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "fullName,asc") String sort
    ) {
        var result = searchTeamInvitationCandidatesUseCase.search(new SearchTeamInvitationCandidatesQuery(teamId, search, userType, campusCode, careerCode, areaCode, page, size, sort));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toInvitationCandidateResponse(result)));
    }

    @PostMapping("/{teamId:[0-9a-fA-F\\-]{36}}/invitations")
    @PreAuthorize("hasAuthority('TEAM_INVITE')")
    @Operation(summary = "Invite user to team")
    public ResponseEntity<ApiResponse<TeamResponse>> invite(@PathVariable UUID teamId, @Valid @RequestBody InviteTeamMemberRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = inviteTeamMemberUseCase.invite(TeamRestMapper.toCommand(teamId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result)));
    }

    @PostMapping("/{teamId:[0-9a-fA-F\\-]{36}}/invitations/bulk")
    @PreAuthorize("hasAuthority('TEAM_INVITE')")
    @Operation(summary = "Invite multiple users to team")
    public ResponseEntity<ApiResponse<BulkTeamInvitationResponse>> bulkInvite(@PathVariable UUID teamId, @Valid @RequestBody BulkInviteTeamMembersRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = bulkInviteTeamMembersUseCase.invite(TeamRestMapper.toCommand(teamId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result)));
    }

    @PostMapping("/invitations/{invitationId:[0-9a-fA-F\\-]{36}}/accept")
    @PreAuthorize("hasAuthority('TEAM_INVITATION_RESPOND')")
    @Operation(summary = "Accept team invitation")
    public ResponseEntity<ApiResponse<TeamResponse>> accept(@PathVariable UUID invitationId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = acceptTeamInvitationUseCase.accept(TeamRestMapper.toRespondCommand(invitationId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result)));
    }

    @PostMapping("/invitations/{invitationId:[0-9a-fA-F\\-]{36}}/reject")
    @PreAuthorize("hasAuthority('TEAM_INVITATION_RESPOND')")
    @Operation(summary = "Reject team invitation")
    public ResponseEntity<ApiResponse<TeamResponse>> reject(@PathVariable UUID invitationId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = rejectTeamInvitationUseCase.reject(TeamRestMapper.toRespondCommand(invitationId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result)));
    }

    @PostMapping("/{teamId:[0-9a-fA-F\\-]{36}}/invitations/{invitationId:[0-9a-fA-F\\-]{36}}/cancel")
    @PreAuthorize("hasAuthority('TEAM_INVITE')")
    @Operation(summary = "Cancel pending team invitation")
    public ResponseEntity<ApiResponse<TeamResponse>> cancel(@PathVariable UUID teamId, @PathVariable UUID invitationId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = cancelTeamInvitationUseCase.cancel(TeamRestMapper.toCancelCommand(teamId, invitationId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(TeamRestMapper.toResponse(result)));
    }
}
