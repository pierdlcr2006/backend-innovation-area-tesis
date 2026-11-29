package com.tecsup.edu.pe.innovationarea.modules.events.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Challenge {

    private final UUID id;
    private final UUID editionId;
    private final String title;
    private final String description;
    private final String problemStatement;
    private final String expectedOutcome;
    private final String sponsor;
    private final String innovationLineCode;
    private final ChallengeStatus status;
    private final UUID createdBy;
    private final UUID updatedBy;
    private final Instant createdAt;
    private final Instant updatedAt;

    public Challenge(UUID id, UUID editionId, String title, String description, String problemStatement,
                     String expectedOutcome, String sponsor, String innovationLineCode, ChallengeStatus status,
                     UUID createdBy, UUID updatedBy, Instant createdAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "Challenge id is required");
        this.editionId = Objects.requireNonNull(editionId, "Edition id is required");
        this.title = InnovationEvent.requireText(title, "Challenge title is required");
        this.description = InnovationEvent.blankToNull(description);
        this.problemStatement = InnovationEvent.requireText(problemStatement, "Challenge problem statement is required");
        this.expectedOutcome = InnovationEvent.blankToNull(expectedOutcome);
        this.sponsor = InnovationEvent.blankToNull(sponsor);
        this.innovationLineCode = innovationLineCode == null || innovationLineCode.isBlank() ? null : innovationLineCode.trim().toUpperCase();
        this.status = Objects.requireNonNull(status, "Challenge status is required");
        this.createdBy = Objects.requireNonNull(createdBy, "Created by is required");
        this.updatedBy = Objects.requireNonNull(updatedBy, "Updated by is required");
        this.createdAt = Objects.requireNonNull(createdAt, "Created date is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Updated date is required");
    }

    public static Challenge create(UUID editionId, String title, String description, String problemStatement,
                                   String expectedOutcome, String sponsor, String innovationLineCode,
                                   ChallengeStatus status, UUID actorId, Instant now) {
        return new Challenge(UUID.randomUUID(), editionId, title, description, problemStatement, expectedOutcome,
                sponsor, innovationLineCode, status, actorId, actorId, now, now);
    }

    public Challenge changeStatus(ChallengeStatus nextStatus, UUID actorId, Instant now) {
        return new Challenge(id, editionId, title, description, problemStatement, expectedOutcome, sponsor,
                innovationLineCode, nextStatus, createdBy, actorId, createdAt, now);
    }

    public Challenge updateDetails(String title, String description, String problemStatement,
                                   String expectedOutcome, String sponsor, String innovationLineCode,
                                   UUID actorId, Instant now) {
        return new Challenge(id, editionId, title, description, problemStatement, expectedOutcome, sponsor,
                innovationLineCode, status, createdBy, actorId, createdAt, now);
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

    public String problemStatement() {
        return problemStatement;
    }

    public String expectedOutcome() {
        return expectedOutcome;
    }

    public String sponsor() {
        return sponsor;
    }

    public String innovationLineCode() {
        return innovationLineCode;
    }

    public ChallengeStatus status() {
        return status;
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
}
