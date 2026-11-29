package com.tecsup.edu.pe.innovationarea.modules.teams.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class TeamProject {

    private final UUID id;
    private final ProjectId projectId;
    private final UserId linkedBy;
    private final Instant linkedAt;
    private final boolean active;
    private final Instant unlinkedAt;

    public TeamProject(UUID id, ProjectId projectId, UserId linkedBy, Instant linkedAt, boolean active, Instant unlinkedAt) {
        this.id = Objects.requireNonNull(id, "Team project id is required");
        this.projectId = Objects.requireNonNull(projectId, "Project id is required");
        this.linkedBy = Objects.requireNonNull(linkedBy, "Project linker is required");
        this.linkedAt = Objects.requireNonNull(linkedAt, "Linked date is required");
        this.active = active;
        this.unlinkedAt = unlinkedAt;
    }

    public static TeamProject create(ProjectId projectId, UserId linkedBy, Instant now) {
        return new TeamProject(UUID.randomUUID(), projectId, linkedBy, now, true, null);
    }

    public TeamProject deactivate(Instant now) {
        return new TeamProject(id, projectId, linkedBy, linkedAt, false, now);
    }

    public UUID id() {
        return id;
    }

    public ProjectId projectId() {
        return projectId;
    }

    public UserId linkedBy() {
        return linkedBy;
    }

    public Instant linkedAt() {
        return linkedAt;
    }

    public boolean active() {
        return active;
    }

    public Instant unlinkedAt() {
        return unlinkedAt;
    }
}
