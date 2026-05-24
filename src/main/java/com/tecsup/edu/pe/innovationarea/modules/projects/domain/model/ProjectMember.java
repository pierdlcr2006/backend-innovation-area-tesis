package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class ProjectMember {

    private final UUID id;
    private final UserId userId;
    private final ProjectMemberRole role;
    private final boolean active;
    private final Instant joinedAt;
    private final Instant removedAt;

    public ProjectMember(UUID id, UserId userId, ProjectMemberRole role, boolean active, Instant joinedAt, Instant removedAt) {
        this.id = Objects.requireNonNull(id, "Project member id is required");
        this.userId = Objects.requireNonNull(userId, "Project member user id is required");
        this.role = Objects.requireNonNull(role, "Project member role is required");
        this.active = active;
        this.joinedAt = Objects.requireNonNull(joinedAt, "Joined date is required");
        this.removedAt = removedAt;
    }

    public static ProjectMember create(UserId userId, ProjectMemberRole role, Instant now) {
        return new ProjectMember(UUID.randomUUID(), userId, role, true, now, null);
    }

    public ProjectMember deactivate(Instant now) {
        return new ProjectMember(id, userId, role, false, joinedAt, now);
    }

    public ProjectMember withRole(ProjectMemberRole nextRole) {
        return new ProjectMember(id, userId, nextRole, active, joinedAt, removedAt);
    }

    public UUID id() {
        return id;
    }

    public UserId userId() {
        return userId;
    }

    public ProjectMemberRole role() {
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
