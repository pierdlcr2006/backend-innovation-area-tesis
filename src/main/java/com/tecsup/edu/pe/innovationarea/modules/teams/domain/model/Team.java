package com.tecsup.edu.pe.innovationarea.modules.teams.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamInvitationNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamMemberAlreadyExistsException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamMemberNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamProjectAlreadyLinkedException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamProjectNotLinkedException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.InvitationId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.TeamId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.TeamVersion;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Team {

    private final TeamId id;
    private String name;
    private String description;
    private CampusCode campusCode;
    private Set<String> tags;
    private TeamStatus status;
    private boolean deleted;
    private TeamVersion version;
    private final UserId createdBy;
    private UserId updatedBy;
    private final Instant createdAt;
    private Instant updatedAt;
    private final List<TeamMember> members;
    private final List<TeamInvitation> invitations;
    private final List<TeamProject> projects;
    private final List<TeamParticipation> participations;

    public Team(
            TeamId id,
            String name,
            String description,
            CampusCode campusCode,
            Set<String> tags,
            TeamStatus status,
            boolean deleted,
            TeamVersion version,
            UserId createdBy,
            UserId updatedBy,
            Instant createdAt,
            Instant updatedAt,
            List<TeamMember> members,
            List<TeamInvitation> invitations,
            List<TeamProject> projects,
            List<TeamParticipation> participations
    ) {
        this.id = Objects.requireNonNull(id, "Team id is required");
        this.name = requireText(name, "Team name is required");
        this.description = blankToNull(description);
        this.campusCode = Objects.requireNonNull(campusCode, "Campus code is required");
        this.tags = normalizeTags(tags);
        this.status = Objects.requireNonNull(status, "Team status is required");
        this.deleted = deleted;
        this.version = Objects.requireNonNull(version, "Team version is required");
        this.createdBy = Objects.requireNonNull(createdBy, "Team creator is required");
        this.updatedBy = Objects.requireNonNull(updatedBy, "Team updater is required");
        this.createdAt = Objects.requireNonNull(createdAt, "Team created date is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Team updated date is required");
        this.members = new ArrayList<>(Objects.requireNonNullElse(members, List.of()));
        this.invitations = new ArrayList<>(Objects.requireNonNullElse(invitations, List.of()));
        this.projects = new ArrayList<>(Objects.requireNonNullElse(projects, List.of()));
        this.participations = new ArrayList<>(Objects.requireNonNullElse(participations, List.of()));
    }

    public static Team create(TeamId id, String name, String description, CampusCode campusCode, Set<String> tags, UserId ownerId, Instant now) {
        Team team = new Team(
                id,
                name,
                description,
                campusCode,
                tags,
                TeamStatus.ACTIVE,
                false,
                TeamVersion.initial(),
                ownerId,
                ownerId,
                now,
                now,
                List.of(TeamMember.create(ownerId, TeamRole.OWNER, now)),
                List.of(),
                List.of(),
                List.of()
        );
        team.record(ownerId, TeamParticipationType.TEAM_CREATED, "Se creó el equipo", now);
        return team;
    }

    public void updateDetails(String name, String description, CampusCode campusCode, Set<String> tags, UserId actorId, Instant now) {
        ensureMutable();
        this.name = requireText(name, "Team name is required");
        this.description = blankToNull(description);
        this.campusCode = Objects.requireNonNull(campusCode, "Campus code is required");
        this.tags = normalizeTags(tags);
        touch(actorId, now);
        record(actorId, TeamParticipationType.TEAM_UPDATED, "Se actualizaron los datos del equipo", now);
    }

    public void markDeleted(UserId actorId, Instant now) {
        ensureMutable();
        this.deleted = true;
        this.status = TeamStatus.ARCHIVED;
        for (int index = 0; index < members.size(); index++) {
            TeamMember member = members.get(index);
            if (member.active()) {
                members.set(index, member.deactivate(now));
            }
        }
        touch(actorId, now);
        record(actorId, TeamParticipationType.TEAM_ARCHIVED, "Se archivó el equipo", now);
    }

    public TeamInvitation inviteMember(UserId invitedUserId, UserId invitedBy, TeamRole role, String message, Instant expiresAt, Instant now) {
        ensureMutable();
        if (isActiveMember(invitedUserId)) {
            throw new TeamMemberAlreadyExistsException(invitedUserId.value());
        }
        TeamInvitation invitation = TeamInvitation.create(invitedUserId, invitedBy, role, message, expiresAt, now);
        invitations.add(invitation);
        touch(invitedBy, now);
        record(invitedBy, invitedUserId, TeamParticipationType.MEMBER_INVITED, "Se invitó a un integrante al equipo", now);
        return invitation;
    }

    public void acceptInvitation(InvitationId invitationId, UserId actorId, Instant now) {
        ensureMutable();
        for (int index = 0; index < invitations.size(); index++) {
            TeamInvitation invitation = invitations.get(index);
            if (invitation.id().equals(invitationId)) {
                TeamInvitation accepted = invitation.accept(now);
                invitations.set(index, accepted);
                if (!isActiveMember(accepted.invitedUserId())) {
                    members.add(TeamMember.create(accepted.invitedUserId(), accepted.role(), now));
                }
                touch(actorId, now);
                record(actorId, accepted.invitedUserId(), TeamParticipationType.INVITATION_ACCEPTED, "Se aceptó la invitación al equipo", now);
                return;
            }
        }
        throw new TeamInvitationNotFoundException(invitationId.value());
    }

    public void rejectInvitation(InvitationId invitationId, UserId actorId, Instant now) {
        resolveInvitation(invitationId, actorId, now, false);
    }

    public void cancelInvitation(InvitationId invitationId, UserId actorId, Instant now) {
        ensureMutable();
        for (int index = 0; index < invitations.size(); index++) {
            TeamInvitation invitation = invitations.get(index);
            if (invitation.id().equals(invitationId)) {
                invitations.set(index, invitation.cancel(now));
                touch(actorId, now);
                record(actorId, invitation.invitedUserId(), TeamParticipationType.INVITATION_CANCELLED, "Se canceló la invitación al equipo", now);
                return;
            }
        }
        throw new TeamInvitationNotFoundException(invitationId.value());
    }

    public void removeMember(UserId userId, UserId actorId, Instant now) {
        ensureMutable();
        for (int index = 0; index < members.size(); index++) {
            TeamMember member = members.get(index);
            if (member.active() && member.userId().equals(userId)) {
                if (member.role() == TeamRole.OWNER && activeOwnersCount() <= 1) {
                    throw new BusinessException("TEAM_LAST_OWNER_REQUIRED",
                            "No se puede retirar al ultimo propietario del equipo");
                }
                members.set(index, member.deactivate(now));
                touch(actorId, now);
                record(actorId, userId, TeamParticipationType.MEMBER_REMOVED, "Se retiró a un integrante del equipo", now);
                return;
            }
        }
        throw new TeamMemberNotFoundException(userId.value());
    }

    public void leave(UserId actorId, Instant now) {
        removeMember(actorId, actorId, now);
        record(actorId, actorId, TeamParticipationType.MEMBER_LEFT, "Un integrante salió del equipo", now);
    }

    public void changeMemberRole(UserId userId, TeamRole nextRole, UserId actorId, Instant now) {
        ensureMutable();
        for (int index = 0; index < members.size(); index++) {
            TeamMember member = members.get(index);
            if (member.active() && member.userId().equals(userId)) {
                if (member.role() == TeamRole.OWNER && nextRole != TeamRole.OWNER && activeOwnersCount() <= 1) {
                    throw new BusinessException("TEAM_LAST_OWNER_REQUIRED",
                            "No se puede cambiar el rol del ultimo propietario del equipo");
                }
                members.set(index, member.withRole(nextRole));
                touch(actorId, now);
                record(actorId, userId, TeamParticipationType.ROLE_CHANGED, "Se cambió el rol de un integrante", now);
                return;
            }
        }
        throw new TeamMemberNotFoundException(userId.value());
    }

    public void linkProject(ProjectId projectId, UserId actorId, Instant now) {
        ensureMutable();
        if (projects.stream().anyMatch(project -> project.active() && project.projectId().equals(projectId))) {
            throw new TeamProjectAlreadyLinkedException(projectId.value());
        }
        projects.add(TeamProject.create(projectId, actorId, now));
        touch(actorId, now);
        record(actorId, TeamParticipationType.PROJECT_LINKED, "Se vinculó un proyecto al equipo", now);
    }

    public void unlinkProject(ProjectId projectId, UserId actorId, Instant now) {
        ensureMutable();
        for (int index = 0; index < projects.size(); index++) {
            TeamProject project = projects.get(index);
            if (project.active() && project.projectId().equals(projectId)) {
                projects.set(index, project.deactivate(now));
                touch(actorId, now);
                record(actorId, TeamParticipationType.PROJECT_UNLINKED, "Se desvinculó un proyecto del equipo", now);
                return;
            }
        }
        throw new TeamProjectNotLinkedException(projectId.value());
    }

    public boolean isActiveMember(UserId userId) {
        return members.stream().anyMatch(member -> member.active() && member.userId().equals(userId));
    }

    public boolean hasActiveMember(UserId userId, TeamRole role) {
        return members.stream().anyMatch(member -> member.active() && member.userId().equals(userId) && member.role() == role);
    }

    public boolean hasPendingInvitationFor(UserId userId, Instant now) {
        return invitations.stream().anyMatch(invitation -> invitation.invitedUserId().equals(userId) && invitation.pendingAt(now));
    }

    public long activeOwnersCount() {
        return members.stream().filter(member -> member.active() && member.role() == TeamRole.OWNER).count();
    }

    public TeamId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public CampusCode campusCode() {
        return campusCode;
    }

    public Set<String> tags() {
        return Collections.unmodifiableSet(tags);
    }

    public TeamStatus status() {
        return status;
    }

    public boolean deleted() {
        return deleted;
    }

    public TeamVersion version() {
        return version;
    }

    public UserId createdBy() {
        return createdBy;
    }

    public UserId updatedBy() {
        return updatedBy;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public List<TeamMember> members() {
        return Collections.unmodifiableList(members);
    }

    public List<TeamInvitation> invitations() {
        return Collections.unmodifiableList(invitations);
    }

    public List<TeamProject> projects() {
        return Collections.unmodifiableList(projects);
    }

    public List<TeamParticipation> participations() {
        return Collections.unmodifiableList(participations);
    }

    private void resolveInvitation(InvitationId invitationId, UserId actorId, Instant now, boolean accepted) {
        ensureMutable();
        for (int index = 0; index < invitations.size(); index++) {
            TeamInvitation invitation = invitations.get(index);
            if (invitation.id().equals(invitationId)) {
                invitations.set(index, accepted ? invitation.accept(now) : invitation.reject(now));
                touch(actorId, now);
                record(actorId, invitation.invitedUserId(), accepted ? TeamParticipationType.INVITATION_ACCEPTED : TeamParticipationType.INVITATION_REJECTED, accepted ? "Se aceptó la invitación al equipo" : "Se rechazó la invitación al equipo", now);
                return;
            }
        }
        throw new TeamInvitationNotFoundException(invitationId.value());
    }

    private void touch(UserId actorId, Instant now) {
        updatedBy = Objects.requireNonNull(actorId, "Team updater is required");
        updatedAt = Objects.requireNonNull(now, "Team updated date is required");
        version = version.next();
    }

    private void record(UserId actorId, TeamParticipationType type, String description, Instant now) {
        participations.add(TeamParticipation.create(actorId, type, description, now));
    }

    private void record(UserId actorId, UserId targetUserId, TeamParticipationType type,
                        String description, Instant now) {
        participations.add(TeamParticipation.create(actorId, targetUserId, type, description, now));
    }

    private void ensureMutable() {
        if (deleted || status == TeamStatus.ARCHIVED) {
            throw new BusinessException("TEAM_ARCHIVED", "Archived teams cannot be modified");
        }
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static Set<String> normalizeTags(Set<String> tags) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String tag : Objects.requireNonNullElse(tags, Set.<String>of())) {
            if (tag != null && !tag.isBlank()) {
                normalized.add(tag.trim().toLowerCase());
            }
        }
        return normalized;
    }
}
