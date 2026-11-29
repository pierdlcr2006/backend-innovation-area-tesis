package com.tecsup.edu.pe.innovationarea.modules.applications.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ApplicationReview(
        UUID id,
        UUID reviewerId,
        ApplicationStatus decision,
        Integer score,
        String comments,
        Instant reviewedAt
) {

    public ApplicationReview {
        id = Objects.requireNonNull(id, "Application review id is required");
        reviewerId = Objects.requireNonNull(reviewerId, "Application reviewer is required");
        decision = Objects.requireNonNull(decision, "Application review decision is required");
        if (score != null && (score < 0 || score > 100)) {
            throw new IllegalArgumentException("Application review score must be between 0 and 100");
        }
        comments = ProjectApplication.blankToNull(comments);
        reviewedAt = Objects.requireNonNull(reviewedAt, "Application review date is required");
    }

    public static ApplicationReview create(UUID reviewerId, ApplicationStatus decision, Integer score, String comments,
                                           Instant now) {
        return new ApplicationReview(UUID.randomUUID(), reviewerId, decision, score, comments, now);
    }
}
