package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class ProjectTimelineEvent {

    private final UUID id;
    private final ProjectTimelineEventType type;
    private final String description;
    private final UserId actorId;
    private final Instant occurredAt;

    public ProjectTimelineEvent(UUID id, ProjectTimelineEventType type, String description, UserId actorId, Instant occurredAt) {
        this.id = Objects.requireNonNull(id, "Timeline event id is required");
        this.type = Objects.requireNonNull(type, "Timeline event type is required");
        this.description = requireText(description, "Timeline event description is required");
        this.actorId = Objects.requireNonNull(actorId, "Timeline actor is required");
        this.occurredAt = Objects.requireNonNull(occurredAt, "Timeline event date is required");
    }

    public static ProjectTimelineEvent create(ProjectTimelineEventType type, String description, UserId actorId, Instant now) {
        return new ProjectTimelineEvent(UUID.randomUUID(), type, description, actorId, now);
    }

    public UUID id() {
        return id;
    }

    public ProjectTimelineEventType type() {
        return type;
    }

    public String description() {
        return description;
    }

    public UserId actorId() {
        return actorId;
    }

    public Instant occurredAt() {
        return occurredAt;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
