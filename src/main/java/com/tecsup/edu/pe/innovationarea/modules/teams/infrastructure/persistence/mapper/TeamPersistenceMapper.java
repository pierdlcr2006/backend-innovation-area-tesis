package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.mapper;

import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamInvitation;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamMember;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamParticipation;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamProject;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.InvitationId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.TeamId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.TeamVersion;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.entity.TeamInvitationJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.entity.TeamJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.entity.TeamMemberJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.entity.TeamParticipationJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.entity.TeamProjectJpaEntity;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

public final class TeamPersistenceMapper {

    private TeamPersistenceMapper() {
    }

    public static Team toDomain(TeamJpaEntity entity) {
        return new Team(
                new TeamId(entity.getId()),
                entity.getName(),
                entity.getDescription(),
                new CampusCode(entity.getCampusCode()),
                tagsToSet(entity.getTags()),
                entity.getStatus(),
                entity.isDeleted(),
                new TeamVersion(entity.getVersion()),
                new UserId(entity.getCreatedBy()),
                new UserId(entity.getUpdatedBy()),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getMembers().stream().map(TeamPersistenceMapper::toDomain).toList(),
                entity.getInvitations().stream().map(TeamPersistenceMapper::toDomain).toList(),
                entity.getProjects().stream().map(TeamPersistenceMapper::toDomain).toList(),
                entity.getParticipations().stream().map(TeamPersistenceMapper::toDomain).toList()
        );
    }

    public static TeamJpaEntity toEntity(Team team) {
        TeamJpaEntity entity = new TeamJpaEntity();
        entity.setId(team.id().value());
        entity.setName(team.name());
        entity.setDescription(team.description());
        entity.setCampusCode(team.campusCode().value());
        entity.setTags(setToTags(team.tags()));
        entity.setStatus(team.status());
        entity.setDeleted(team.deleted());
        entity.setVersion(team.version().value());
        entity.setCreatedBy(team.createdBy().value());
        entity.setUpdatedBy(team.updatedBy().value());
        entity.setCreatedAt(team.createdAt());
        entity.setUpdatedAt(team.updatedAt());
        entity.setMembers(team.members().stream().map(member -> toEntity(member, entity)).collect(Collectors.toCollection(LinkedHashSet::new)));
        entity.setInvitations(team.invitations().stream().map(invitation -> toEntity(invitation, entity)).collect(Collectors.toCollection(LinkedHashSet::new)));
        entity.setProjects(team.projects().stream().map(project -> toEntity(project, entity)).collect(Collectors.toCollection(LinkedHashSet::new)));
        entity.setParticipations(team.participations().stream().map(participation -> toEntity(participation, entity)).collect(Collectors.toCollection(LinkedHashSet::new)));
        return entity;
    }

    private static TeamMember toDomain(TeamMemberJpaEntity entity) {
        return new TeamMember(entity.getId(), new UserId(entity.getUserId()), entity.getRole(), entity.isActive(), entity.getJoinedAt(), entity.getRemovedAt());
    }

    private static TeamInvitation toDomain(TeamInvitationJpaEntity entity) {
        return new TeamInvitation(new InvitationId(entity.getId()), new UserId(entity.getInvitedUserId()), new UserId(entity.getInvitedBy()), entity.getRole(), entity.getStatus(), entity.getMessage(), entity.getExpiresAt(), entity.getRespondedAt(), entity.getCreatedAt());
    }

    private static TeamProject toDomain(TeamProjectJpaEntity entity) {
        return new TeamProject(entity.getId(), new ProjectId(entity.getProjectId()), new UserId(entity.getLinkedBy()), entity.getLinkedAt(), entity.isActive(), entity.getUnlinkedAt());
    }

    private static TeamParticipation toDomain(TeamParticipationJpaEntity entity) {
        return new TeamParticipation(entity.getId(), new UserId(entity.getActorId()),
                entity.getTargetUserId() == null ? null : new UserId(entity.getTargetUserId()),
                entity.getType(), entity.getDescription(), entity.getOccurredAt());
    }

    private static TeamMemberJpaEntity toEntity(TeamMember member, TeamJpaEntity team) {
        TeamMemberJpaEntity entity = new TeamMemberJpaEntity();
        entity.setId(member.id());
        entity.setTeam(team);
        entity.setUserId(member.userId().value());
        entity.setRole(member.role());
        entity.setActive(member.active());
        entity.setJoinedAt(member.joinedAt());
        entity.setRemovedAt(member.removedAt());
        return entity;
    }

    private static TeamInvitationJpaEntity toEntity(TeamInvitation invitation, TeamJpaEntity team) {
        TeamInvitationJpaEntity entity = new TeamInvitationJpaEntity();
        entity.setId(invitation.id().value());
        entity.setTeam(team);
        entity.setInvitedUserId(invitation.invitedUserId().value());
        entity.setInvitedBy(invitation.invitedBy().value());
        entity.setRole(invitation.role());
        entity.setStatus(invitation.status());
        entity.setMessage(invitation.message());
        entity.setExpiresAt(invitation.expiresAt());
        entity.setRespondedAt(invitation.respondedAt());
        entity.setCreatedAt(invitation.createdAt());
        return entity;
    }

    private static TeamProjectJpaEntity toEntity(TeamProject project, TeamJpaEntity team) {
        TeamProjectJpaEntity entity = new TeamProjectJpaEntity();
        entity.setId(project.id());
        entity.setTeam(team);
        entity.setProjectId(project.projectId().value());
        entity.setLinkedBy(project.linkedBy().value());
        entity.setLinkedAt(project.linkedAt());
        entity.setActive(project.active());
        entity.setUnlinkedAt(project.unlinkedAt());
        return entity;
    }

    private static TeamParticipationJpaEntity toEntity(TeamParticipation participation, TeamJpaEntity team) {
        TeamParticipationJpaEntity entity = new TeamParticipationJpaEntity();
        entity.setId(participation.id());
        entity.setTeam(team);
        entity.setActorId(participation.actorId().value());
        entity.setTargetUserId(participation.targetUserId() == null ? null : participation.targetUserId().value());
        entity.setType(participation.type());
        entity.setDescription(participation.description());
        entity.setOccurredAt(participation.occurredAt());
        return entity;
    }

    private static Set<String> tagsToSet(String tags) {
        if (tags == null || tags.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static String setToTags(Set<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return null;
        }
        return String.join(",", tags);
    }
}
