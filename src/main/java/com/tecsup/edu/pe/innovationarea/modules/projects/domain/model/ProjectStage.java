package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.InvalidProjectScheduleException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class ProjectStage {

    private final UUID id;
    private final String name;
    private final String description;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final boolean completed;
    private final int orderIndex;
    private final UserId createdBy;
    private final Instant createdAt;
    private final Instant completedAt;

    public ProjectStage(UUID id, String name, String description, LocalDate startDate, LocalDate endDate, boolean completed, int orderIndex, UserId createdBy, Instant createdAt, Instant completedAt) {
        this.id = Objects.requireNonNull(id, "Project stage id is required");
        this.name = requireText(name, "Project stage name is required");
        this.description = blankToNull(description);
        validateDateRange(startDate, endDate);
        this.startDate = startDate;
        this.endDate = endDate;
        this.completed = completed;
        this.orderIndex = Math.max(orderIndex, 0);
        this.createdBy = Objects.requireNonNull(createdBy, "Project stage creator is required");
        this.createdAt = Objects.requireNonNull(createdAt, "Project stage created date is required");
        this.completedAt = completedAt;
    }

    public static ProjectStage create(String name, String description, LocalDate startDate, LocalDate endDate, int orderIndex, UserId actorId, Instant now) {
        return new ProjectStage(UUID.randomUUID(), name, description, startDate, endDate, false, orderIndex, actorId, now, null);
    }

    public ProjectStage complete(Instant now) {
        return new ProjectStage(id, name, description, startDate, endDate, true, orderIndex, createdBy, createdAt, now);
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public LocalDate startDate() {
        return startDate;
    }

    public LocalDate endDate() {
        return endDate;
    }

    public boolean completed() {
        return completed;
    }

    public int orderIndex() {
        return orderIndex;
    }

    public UserId createdBy() {
        return createdBy;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant completedAt() {
        return completedAt;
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

    private static void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new InvalidProjectScheduleException("Project stage start date cannot be after end date");
        }
    }
}
