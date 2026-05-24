package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class ProjectKpi {

    private final UUID id;
    private final String code;
    private final String name;
    private final String value;
    private final Instant measuredAt;

    public ProjectKpi(UUID id, String code, String name, String value, Instant measuredAt) {
        this.id = Objects.requireNonNull(id, "Project KPI id is required");
        this.code = requireText(code, "KPI code is required").toUpperCase();
        this.name = requireText(name, "KPI name is required");
        this.value = requireText(value, "KPI value is required");
        this.measuredAt = Objects.requireNonNull(measuredAt, "KPI measurement date is required");
    }

    public static ProjectKpi create(String code, String name, String value, Instant measuredAt) {
        return new ProjectKpi(UUID.randomUUID(), code, name, value, measuredAt);
    }

    public UUID id() {
        return id;
    }

    public String code() {
        return code;
    }

    public String name() {
        return name;
    }

    public String value() {
        return value;
    }

    public Instant measuredAt() {
        return measuredAt;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
