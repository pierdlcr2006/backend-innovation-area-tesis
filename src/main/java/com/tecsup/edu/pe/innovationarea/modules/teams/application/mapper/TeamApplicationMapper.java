package com.tecsup.edu.pe.innovationarea.modules.teams.application.mapper;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamInvitationResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamMemberResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamParticipationResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamProjectResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamInvitation;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamMember;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamParticipation;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamProject;

public final class TeamApplicationMapper {

    private TeamApplicationMapper() {
    }

    public static TeamResult toResult(Team team) {
        return new TeamResult(
                team.id().value(),
                team.name(),
                team.description(),
                team.campusCode().value(),
                team.status().name(),
                team.deleted(),
                team.version().value(),
                team.tags(),
                team.createdBy().value(),
                team.updatedBy().value(),
                team.createdAt(),
                team.updatedAt(),
                team.members().stream().map(TeamApplicationMapper::toResult).toList(),
                team.invitations().stream().map(TeamApplicationMapper::toResult).toList(),
                team.projects().stream().map(TeamApplicationMapper::toResult).toList(),
                team.participations().stream().map(TeamApplicationMapper::toResult).toList()
        );
    }

    public static TeamSummaryResult toSummary(Team team) {
        return new TeamSummaryResult(
                team.id().value(),
                team.name(),
                team.description(),
                team.campusCode().value(),
                team.status().name(),
                team.version().value(),
                team.tags(),
                team.createdBy().value(),
                team.createdAt(),
                team.updatedAt()
        );
    }

    public static TeamMemberResult toResult(TeamMember member) {
        return new TeamMemberResult(member.id(), member.userId().value(), member.role().name(), member.active(), member.joinedAt(), member.removedAt());
    }

    public static TeamInvitationResult toResult(TeamInvitation invitation) {
        return new TeamInvitationResult(invitation.id().value(), invitation.invitedUserId().value(), invitation.invitedBy().value(), invitation.role().name(), invitation.status().name(), invitation.message(), invitation.expiresAt(), invitation.respondedAt(), invitation.createdAt());
    }

    public static TeamProjectResult toResult(TeamProject project) {
        return new TeamProjectResult(project.id(), project.projectId().value(), project.linkedBy().value(), project.linkedAt(), project.active(), project.unlinkedAt());
    }

    public static TeamParticipationResult toResult(TeamParticipation participation) {
        return new TeamParticipationResult(participation.id(), participation.actorId().value(),
                participation.targetUserId() == null ? null : participation.targetUserId().value(),
                participation.type().name(), participation.description(), participation.occurredAt());
    }
}
