package com.tecsup.edu.pe.innovationarea.modules.teams.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class TeamParticipation {

    private final UUID id;
    private final UserId actorId;
    private final UserId targetUserId;
    private final TeamParticipationType type;
    private final String description;
    private final Instant occurredAt;

    public TeamParticipation(UUID id, UserId actorId, TeamParticipationType type, String description, Instant occurredAt) {
        this(id, actorId, null, type, description, occurredAt);
    }

    public TeamParticipation(UUID id, UserId actorId, UserId targetUserId, TeamParticipationType type,
                             String description, Instant occurredAt) {
        this.id = Objects.requireNonNull(id, "Participation id is required");
        this.actorId = Objects.requireNonNull(actorId, "Participation actor is required");
        this.targetUserId = targetUserId;
        this.type = Objects.requireNonNull(type, "Participation type is required");
        this.description = requireText(description, "Participation description is required");
        this.occurredAt = Objects.requireNonNull(occurredAt, "Participation date is required");
    }

    public static TeamParticipation create(UserId actorId, TeamParticipationType type, String description, Instant now) {
        return new TeamParticipation(UUID.randomUUID(), actorId, type, description, now);
    }

    public static TeamParticipation create(UserId actorId, UserId targetUserId, TeamParticipationType type,
                                           String description, Instant now) {
        return new TeamParticipation(UUID.randomUUID(), actorId, targetUserId, type, description, now);
    }

    public UUID id() {
        return id;
    }

    public UserId actorId() {
        return actorId;
    }

    public UserId targetUserId() {
        return targetUserId;
    }

    public TeamParticipationType type() {
        return type;
    }

    public String description() {
        return description;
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
