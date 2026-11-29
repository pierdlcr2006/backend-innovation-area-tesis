package com.tecsup.edu.pe.innovationarea.modules.applications.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ApplicationMember(
        UUID id,
        UUID userId,
        Instant createdAt
) {

    public ApplicationMember {
        id = Objects.requireNonNull(id, "Application member id is required");
        userId = Objects.requireNonNull(userId, "Application member user id is required");
        createdAt = Objects.requireNonNull(createdAt, "Member created date is required");
    }

    public static ApplicationMember create(UUID userId, Instant now) {
        return new ApplicationMember(UUID.randomUUID(), userId, now);
    }
}
