package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.InnovationLineId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class InnovationLine {

    private final InnovationLineId id;
    private final String code;
    private final String name;
    private final String description;
    private final boolean active;
    private final Instant createdAt;
    private final Instant updatedAt;

    public InnovationLine(InnovationLineId id, String code, String name, String description, boolean active, Instant createdAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "Innovation line id is required");
        this.code = requireText(code, "Innovation line code is required").toUpperCase();
        this.name = requireText(name, "Innovation line name is required");
        this.description = blankToNull(description);
        this.active = active;
        this.createdAt = Objects.requireNonNull(createdAt, "Created date is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Updated date is required");
    }

    public static InnovationLine create(String code, String name, String description, Instant now) {
        return new InnovationLine(new InnovationLineId(UUID.randomUUID()), code, name, description, true, now, now);
    }

    public InnovationLine update(String name, String description, boolean active, Instant now) {
        if (now.isBefore(updatedAt)) {
            throw new IllegalArgumentException("La fecha de actualizacion no puede ser anterior a la ultima modificacion");
        }
        return new InnovationLine(id, code, name, description, active, createdAt, now);
    }

    public InnovationLineId id() {
        return id;
    }

    public String code() {
        return code;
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

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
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
}
