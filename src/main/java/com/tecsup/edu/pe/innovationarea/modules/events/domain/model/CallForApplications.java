package com.tecsup.edu.pe.innovationarea.modules.events.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class CallForApplications {

    private final UUID id;
    private final UUID editionId;
    private final String title;
    private final String description;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final CallStatus status;
    private final String rules;
    private final String requirements;
    private final Integer maxTeamSize;
    private final UUID createdBy;
    private final UUID updatedBy;
    private final Instant createdAt;
    private final Instant updatedAt;

    public CallForApplications(UUID id, UUID editionId, String title, String description, LocalDate startDate,
                               LocalDate endDate, CallStatus status, String rules, String requirements,
                               Integer maxTeamSize, UUID createdBy, UUID updatedBy, Instant createdAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "Call id is required");
        this.editionId = Objects.requireNonNull(editionId, "Edition id is required");
        this.title = InnovationEvent.requireText(title, "Call title is required");
        this.description = InnovationEvent.blankToNull(description);
        this.startDate = Objects.requireNonNull(startDate, "Call start date is required");
        this.endDate = Objects.requireNonNull(endDate, "Call end date is required");
        EventEdition.validateRange(startDate, endDate);
        this.status = Objects.requireNonNull(status, "Call status is required");
        this.rules = InnovationEvent.blankToNull(rules);
        this.requirements = InnovationEvent.blankToNull(requirements);
        this.maxTeamSize = validateMaxTeamSize(maxTeamSize);
        this.createdBy = Objects.requireNonNull(createdBy, "Created by is required");
        this.updatedBy = Objects.requireNonNull(updatedBy, "Updated by is required");
        this.createdAt = Objects.requireNonNull(createdAt, "Created date is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Updated date is required");
    }

    public static CallForApplications create(UUID editionId, String title, String description, LocalDate startDate,
                                             LocalDate endDate, CallStatus status, String rules, String requirements,
                                             Integer maxTeamSize, UUID actorId, Instant now) {
        return new CallForApplications(UUID.randomUUID(), editionId, title, description, startDate, endDate, status,
                rules, requirements, maxTeamSize, actorId, actorId, now, now);
    }

    public CallForApplications changeStatus(CallStatus nextStatus, UUID actorId, Instant now) {
        return new CallForApplications(id, editionId, title, description, startDate, endDate, nextStatus, rules,
                requirements, maxTeamSize, createdBy, actorId, createdAt, now);
    }

    public CallForApplications updateDetails(String title, String description, LocalDate startDate, LocalDate endDate,
                                             String rules, String requirements, Integer maxTeamSize, UUID actorId,
                                             Instant now) {
        return new CallForApplications(id, editionId, title, description, startDate, endDate, status, rules,
                requirements, maxTeamSize, createdBy, actorId, createdAt, now);
    }

    public UUID id() {
        return id;
    }

    public UUID editionId() {
        return editionId;
    }

    public String title() {
        return title;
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

    public CallStatus status() {
        return status;
    }

    public String rules() {
        return rules;
    }

    public String requirements() {
        return requirements;
    }

    public Integer maxTeamSize() {
        return maxTeamSize;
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

    private static Integer validateMaxTeamSize(Integer value) {
        if (value != null && value < 1) {
            throw new BusinessException("EVENT_VALIDATION_ERROR", "Max team size must be greater than zero");
        }
        return value;
    }
}
