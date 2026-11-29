package com.tecsup.edu.pe.innovationarea.modules.teams.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class TeamMember {

    private final UUID id;
    private final UserId userId;
    private final TeamRole role;
    private final boolean active;
    private final Instant joinedAt;
    private final Instant removedAt;

    public TeamMember(UUID id, UserId userId, TeamRole role, boolean active, Instant joinedAt, Instant removedAt) {
        this.id = Objects.requireNonNull(id, "Team member id is required");
        this.userId = Objects.requireNonNull(userId, "Team member user id is required");
        this.role = Objects.requireNonNull(role, "Team member role is required");
        this.active = active;
        this.joinedAt = Objects.requireNonNull(joinedAt, "Joined date is required");
        this.removedAt = removedAt;
    }

    public static TeamMember create(UserId userId, TeamRole role, Instant now) {
        return new TeamMember(UUID.randomUUID(), userId, role, true, now, null);
    }

    public TeamMember deactivate(Instant now) {
        return new TeamMember(id, userId, role, false, joinedAt, now);
    }

    public TeamMember withRole(TeamRole nextRole) {
        return new TeamMember(id, userId, nextRole, active, joinedAt, removedAt);
    }

    public UUID id() {
        return id;
    }

    public UserId userId() {
        return userId;
    }

    public TeamRole role() {
        return role;
    }

    public boolean active() {
        return active;
    }

    public Instant joinedAt() {
        return joinedAt;
    }

    public Instant removedAt() {
        return removedAt;
    }
}
