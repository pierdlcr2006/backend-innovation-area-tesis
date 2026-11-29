package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class ProjectEvaluation {

    private final UUID id;
    private final UserId reviewerId;
    private final BigDecimal score;
    private final String comments;
    private final Instant evaluatedAt;

    public ProjectEvaluation(UUID id, UserId reviewerId, BigDecimal score, String comments, Instant evaluatedAt) {
        this.id = Objects.requireNonNull(id, "Project evaluation id is required");
        this.reviewerId = Objects.requireNonNull(reviewerId, "Reviewer is required");
        this.score = Objects.requireNonNull(score, "Evaluation score is required");
        this.comments = blankToNull(comments);
        this.evaluatedAt = Objects.requireNonNull(evaluatedAt, "Evaluated date is required");
    }

    public static ProjectEvaluation create(UserId reviewerId, BigDecimal score, String comments, Instant now) {
        return new ProjectEvaluation(UUID.randomUUID(), reviewerId, score, comments, now);
    }

    public UUID id() {
        return id;
    }

    public UserId reviewerId() {
        return reviewerId;
    }

    public BigDecimal score() {
        return score;
    }

    public String comments() {
        return comments;
    }

    public Instant evaluatedAt() {
        return evaluatedAt;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
