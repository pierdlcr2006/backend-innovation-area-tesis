package com.tecsup.edu.pe.innovationarea.modules.events.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class InnovationEvent {

    private final UUID id;
    private final InnovationEventType type;
    private final String name;
    private final String description;
    private final boolean active;
    private final UUID createdBy;
    private final UUID updatedBy;
    private final Instant createdAt;
    private final Instant updatedAt;

    public InnovationEvent(UUID id, InnovationEventType type, String name, String description, boolean active,
                           UUID createdBy, UUID updatedBy, Instant createdAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "Event id is required");
        this.type = Objects.requireNonNull(type, "Event type is required");
        this.name = requireText(name, "Event name is required");
        this.description = blankToNull(description);
        this.active = active;
        this.createdBy = Objects.requireNonNull(createdBy, "Created by is required");
        this.updatedBy = Objects.requireNonNull(updatedBy, "Updated by is required");
        this.createdAt = Objects.requireNonNull(createdAt, "Created date is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Updated date is required");
    }

    public static InnovationEvent create(InnovationEventType type, String name, String description, UUID actorId, Instant now) {
        return new InnovationEvent(UUID.randomUUID(), type, name, description, true, actorId, actorId, now, now);
    }

    public InnovationEvent updateDetails(String name, String description, boolean active, UUID actorId, Instant now) {
        return new InnovationEvent(id, type, name, description, active, createdBy, actorId, createdAt, now);
    }

    public UUID id() {
        return id;
    }

    public InnovationEventType type() {
        return type;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public boolean active() {
        return active;
    }

    public UUID createdBy() {
        return createdBy;
    }

    public UUID updatedBy() {
        return updatedBy;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("EVENT_VALIDATION_ERROR", message);
        }
        return value.trim();
    }

    static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
