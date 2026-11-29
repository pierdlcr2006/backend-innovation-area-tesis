package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.mapper;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.CancelTeamInvitationCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.BulkInviteTeamMemberItemCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.BulkInviteTeamMembersCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.ChangeTeamMemberRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.CreateTeamCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.DeleteTeamCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.InviteTeamMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.LeaveTeamCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.LinkTeamProjectCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.RemoveTeamMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.RespondTeamInvitationCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.UpdateTeamCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.query.SearchTeamsQuery;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.BulkTeamInvitationCreatedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.BulkTeamInvitationResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.BulkTeamInvitationSkippedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamActivityActorResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamActivityResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamInvitationCandidateResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamInvitationDetailsResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamInvitationResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamInvitationUserResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamMemberDetailsResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamMemberResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamMemberUserResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamParticipationResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamProjectResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.BulkInviteTeamMemberItemRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.BulkInviteTeamMembersRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.ChangeTeamMemberRoleRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.CreateTeamRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.InviteTeamMemberRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.LinkTeamProjectRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request.UpdateTeamRequest;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.BulkTeamInvitationCreatedResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.BulkTeamInvitationResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.BulkTeamInvitationSkippedResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamActivityActorResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamActivityResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamInvitationCandidateResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamInvitationResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamInvitationUserResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamMemberResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamMemberUserResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamParticipationResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamProjectResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamResponse;
import com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.response.TeamSummaryResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;

import java.util.UUID;

public final class TeamRestMapper {

    private TeamRestMapper() {
    }

    public static CreateTeamCommand toCommand(CreateTeamRequest request, UUID actorId) {
        return new CreateTeamCommand(request.name(), request.description(), request.campusCode(), request.tags(), actorId);
    }

    public static UpdateTeamCommand toCommand(UUID teamId, UpdateTeamRequest request, UUID actorId) {
        return new UpdateTeamCommand(teamId, request.name(), request.description(), request.campusCode(), request.tags(), actorId);
    }

    public static DeleteTeamCommand toDeleteCommand(UUID teamId, UUID actorId) {
        return new DeleteTeamCommand(teamId, actorId);
    }

    public static InviteTeamMemberCommand toCommand(UUID teamId, InviteTeamMemberRequest request, UUID actorId) {
        int expiresInDays = request.expiresInDays() == null ? 7 : request.expiresInDays();
        return new InviteTeamMemberCommand(teamId, request.invitedUserId(), request.role(), request.message(), expiresInDays, actorId);
    }

    public static BulkInviteTeamMembersCommand toCommand(UUID teamId, BulkInviteTeamMembersRequest request, UUID actorId) {
        int expiresInDays = request.expiresInDays() == null ? 7 : request.expiresInDays();
        return new BulkInviteTeamMembersCommand(
                teamId,
                request.members().stream().map(TeamRestMapper::toCommand).toList(),
                request.message(),
                expiresInDays,
                actorId,
                request.sendEmail()
        );
    }

    private static BulkInviteTeamMemberItemCommand toCommand(BulkInviteTeamMemberItemRequest request) {
        return new BulkInviteTeamMemberItemCommand(request.userId(), request.role());
    }

    public static RespondTeamInvitationCommand toRespondCommand(UUID invitationId, UUID actorId) {
        return new RespondTeamInvitationCommand(invitationId, actorId);
    }

    public static CancelTeamInvitationCommand toCancelCommand(UUID teamId, UUID invitationId, UUID actorId) {
        return new CancelTeamInvitationCommand(teamId, invitationId, actorId);
    }

    public static RemoveTeamMemberCommand toRemoveMemberCommand(UUID teamId, UUID userId, UUID actorId) {
        return new RemoveTeamMemberCommand(teamId, userId, actorId);
    }

    public static LeaveTeamCommand toLeaveCommand(UUID teamId, UUID actorId) {
        return new LeaveTeamCommand(teamId, actorId);
    }

    public static ChangeTeamMemberRoleCommand toCommand(UUID teamId, UUID userId, ChangeTeamMemberRoleRequest request, UUID actorId) {
        return new ChangeTeamMemberRoleCommand(teamId, userId, request.role(), actorId);
    }

    public static LinkTeamProjectCommand toCommand(UUID teamId, LinkTeamProjectRequest request, UUID actorId) {
        return new LinkTeamProjectCommand(teamId, request.projectId(), actorId);
    }

    public static LinkTeamProjectCommand toUnlinkCommand(UUID teamId, UUID projectId, UUID actorId) {
        return new LinkTeamProjectCommand(teamId, projectId, actorId);
    }

    public static SearchTeamsQuery toQuery(String search, String campusCode, String status, UUID memberId, UUID projectId, String tag, int page, int size, String sort) {
        return new SearchTeamsQuery(search, campusCode, status, memberId, projectId, tag, page, size, sort);
    }

    public static TeamResponse toResponse(TeamResult result, UUID viewerId) {
        boolean manager = result.members().stream().anyMatch(member -> member.active()
                && member.userId().equals(viewerId)
                && ("OWNER".equals(member.role()) || "CO_OWNER".equals(member.role())));
        return new TeamResponse(
                result.id(),
                result.name(),
                result.description(),
                result.campusCode(),
                result.status(),
                result.deleted(),
                result.version(),
                result.tags(),
                result.createdBy(),
                result.updatedBy(),
                result.createdAt(),
                result.updatedAt(),
                result.members().stream().map(TeamRestMapper::toResponse).toList(),
                result.invitations().stream()
                        .filter(invitation -> manager || invitation.invitedUserId().equals(viewerId))
                        .map(TeamRestMapper::toResponse).toList(),
                result.projects().stream().map(TeamRestMapper::toResponse).toList(),
                (manager ? result.participations() : result.participations().stream()
                        .filter(participation -> viewerId.equals(participation.targetUserId())).toList())
                        .stream().map(TeamRestMapper::toResponse).toList()
        );
    }

    public static PageResponse<TeamSummaryResponse> toResponse(PagedResult<TeamSummaryResult> result) {
        return new PageResponse<>(
                result.content().stream().map(TeamRestMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.first(),
                result.last()
        );
    }

    public static PageResponse<TeamInvitationCandidateResponse> toInvitationCandidateResponse(PagedResult<TeamInvitationCandidateResult> result) {
        return new PageResponse<>(
                result.content().stream().map(TeamRestMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.first(),
                result.last()
        );
    }

    public static BulkTeamInvitationResponse toResponse(BulkTeamInvitationResult result) {
        return new BulkTeamInvitationResponse(
                result.teamId(),
                result.created().stream().map(TeamRestMapper::toResponse).toList(),
                result.skipped().stream().map(TeamRestMapper::toResponse).toList()
        );
    }

    private static BulkTeamInvitationCreatedResponse toResponse(BulkTeamInvitationCreatedResult result) {
        return new BulkTeamInvitationCreatedResponse(result.userId(), result.invitationId(), result.role(), result.status());
    }

    private static BulkTeamInvitationSkippedResponse toResponse(BulkTeamInvitationSkippedResult result) {
        return new BulkTeamInvitationSkippedResponse(result.userId(), result.reason());
    }

    public static TeamSummaryResponse toResponse(TeamSummaryResult result) {
        return new TeamSummaryResponse(result.id(), result.name(), result.description(), result.campusCode(), result.status(), result.version(), result.tags(), result.createdBy(), result.createdAt(), result.updatedAt());
    }

    public static TeamMemberResponse toResponse(TeamMemberResult result) {
        return new TeamMemberResponse(result.id(), null, result.role(), result.active(), result.joinedAt(), result.removedAt());
    }

    public static TeamMemberResponse toResponse(TeamMemberDetailsResult result) {
        return new TeamMemberResponse(result.id(), toResponse(result.user()), result.role(), result.active(), result.joinedAt(), result.removedAt());
    }

    private static TeamMemberUserResponse toResponse(TeamMemberUserResult result) {
        if (result == null) {
            return null;
        }
        return new TeamMemberUserResponse(result.id(), result.fullName(), result.institutionalEmail(), result.userType(), result.campusCode(), result.photoUrl());
    }

    public static TeamInvitationResponse toResponse(TeamInvitationResult result) {
        return new TeamInvitationResponse(result.id(), result.invitedUserId(), result.invitedBy(), null, null, result.role(), result.status(), result.message(), result.expiresAt(), result.respondedAt(), result.createdAt());
    }

    public static TeamInvitationResponse toResponse(TeamInvitationDetailsResult result) {
        return new TeamInvitationResponse(result.id(), result.invitedUserId(), result.invitedBy(), toResponse(result.invitedUser()), toResponse(result.invitedByUser()), result.role(), result.status(), result.message(), result.expiresAt(), result.respondedAt(), result.createdAt());
    }

    private static TeamInvitationUserResponse toResponse(TeamInvitationUserResult result) {
        if (result == null) {
            return null;
        }
        return new TeamInvitationUserResponse(result.id(), result.fullName(), result.institutionalEmail(), result.userType(), result.campusCode(), result.photoUrl());
    }

    public static TeamInvitationCandidateResponse toResponse(TeamInvitationCandidateResult result) {
        return new TeamInvitationCandidateResponse(result.id(), result.fullName(), result.institutionalEmail(), result.userType(), result.campusCode(), result.careerCode(), result.areaCode(), result.photoUrl());
    }

    public static TeamProjectResponse toResponse(TeamProjectResult result) {
        return new TeamProjectResponse(result.id(), result.projectId(), result.linkedBy(), result.linkedAt(), result.active(), result.unlinkedAt());
    }

    public static TeamParticipationResponse toResponse(TeamParticipationResult result) {
        return new TeamParticipationResponse(result.id(), result.actorId(), result.targetUserId(),
                result.type(), result.description(), result.occurredAt());
    }

    public static TeamActivityResponse toResponse(TeamActivityResult result) {
        return new TeamActivityResponse(result.id(), toResponse(result.actor()), result.targetUserId(),
                result.type(), result.description(), result.occurredAt());
    }

    private static TeamActivityActorResponse toResponse(TeamActivityActorResult result) {
        if (result == null) {
            return null;
        }
        return new TeamActivityActorResponse(result.id(), result.fullName(), result.institutionalEmail(), result.userType(), result.campusCode(), result.photoUrl());
    }
}
