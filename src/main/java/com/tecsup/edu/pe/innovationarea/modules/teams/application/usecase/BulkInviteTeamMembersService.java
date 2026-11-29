package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.BulkInviteTeamMemberItemCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.BulkInviteTeamMembersCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.BulkTeamInvitationCreatedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.BulkTeamInvitationResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.BulkTeamInvitationSkippedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.BulkInviteTeamMembersUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamInvitationNotificationPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamInvitation;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamRole;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.service.TeamMembershipPolicy;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
public class BulkInviteTeamMembersService implements BulkInviteTeamMembersUseCase {

    private static final String USER_NOT_FOUND = "USER_NOT_FOUND";
    private static final String USER_ALREADY_MEMBER = "USER_ALREADY_MEMBER";
    private static final String INVITATION_ALREADY_PENDING = "INVITATION_ALREADY_PENDING";
    private static final String DUPLICATED_IN_REQUEST = "DUPLICATED_IN_REQUEST";

    private final TeamRepositoryPort teamRepository;
    private final UserLookupPort userLookup;
    private final TeamInvitationNotificationPort notificationPort;
    private final TeamEventPublisherPort eventPublisher;
    private final TeamMembershipPolicy membershipPolicy = new TeamMembershipPolicy();
    private final Clock clock;

    public BulkInviteTeamMembersService(TeamRepositoryPort teamRepository, UserLookupPort userLookup, TeamInvitationNotificationPort notificationPort, TeamEventPublisherPort eventPublisher, Clock clock) {
        this.teamRepository = teamRepository;
        this.userLookup = userLookup;
        this.notificationPort = notificationPort;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public BulkTeamInvitationResult invite(BulkInviteTeamMembersCommand command) {
        TeamUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        var team = teamRepository.findById(command.teamId())
                .orElseThrow(() -> new TeamNotFoundException(command.teamId()));
        TeamUseCaseSupport.ensureManager(team, command.actorId());

        Instant now = clock.instant();
        Instant expiresAt = now.plus(Duration.ofDays(Math.max(command.expiresInDays(), 1)));
        UserId actorId = new UserId(command.actorId());
        List<BulkTeamInvitationCreatedResult> created = new ArrayList<>();
        List<BulkTeamInvitationSkippedResult> skipped = new ArrayList<>();
        Set<UUID> requestedUsers = new HashSet<>();
        List<TeamInvitation> createdInvitations = new ArrayList<>();

        for (BulkInviteTeamMemberItemCommand item : Objects.requireNonNullElse(command.members(), List.<BulkInviteTeamMemberItemCommand>of())) {
            UUID userId = item.userId();
            if (userId == null) {
                skipped.add(new BulkTeamInvitationSkippedResult(null, USER_NOT_FOUND));
                continue;
            }
            if (!requestedUsers.add(userId)) {
                skipped.add(new BulkTeamInvitationSkippedResult(userId, DUPLICATED_IN_REQUEST));
                continue;
            }
            if (!userLookup.existsActiveById(userId)) {
                skipped.add(new BulkTeamInvitationSkippedResult(userId, USER_NOT_FOUND));
                continue;
            }

            UserId invitedUserId = new UserId(userId);
            if (team.isActiveMember(invitedUserId)) {
                skipped.add(new BulkTeamInvitationSkippedResult(userId, USER_ALREADY_MEMBER));
                continue;
            }
            if (team.hasPendingInvitationFor(invitedUserId, now)) {
                skipped.add(new BulkTeamInvitationSkippedResult(userId, INVITATION_ALREADY_PENDING));
                continue;
            }

            TeamRole role = TeamUseCaseSupport.parseRole(item.role(), TeamRole.MEMBER);
            if (role == TeamRole.OWNER || role == TeamRole.CO_OWNER) {
                TeamUseCaseSupport.ensureOwner(team, command.actorId());
            }
            membershipPolicy.ensureAssignableRole(role);
            TeamInvitation invitation = team.inviteMember(invitedUserId, actorId, role, command.message(), expiresAt, now);
            createdInvitations.add(invitation);
            created.add(new BulkTeamInvitationCreatedResult(
                    userId,
                    invitation.id().value(),
                    invitation.role().name(),
                    invitation.status().name()
            ));
        }

        if (!created.isEmpty()) {
            var saved = teamRepository.save(team);
            for (TeamInvitation invitation : createdInvitations) {
                notificationPort.notifyInvitation(saved.id().value(), saved.name(), invitation.id().value(), invitation.invitedUserId().value(), command.sendEmail());
            }
            eventPublisher.publishTeamChanged(saved.id().value(), "TEAM_MEMBERS_BULK_INVITED");
        }

        return new BulkTeamInvitationResult(command.teamId(), List.copyOf(created), List.copyOf(skipped));
    }
}
