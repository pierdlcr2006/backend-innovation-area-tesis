package com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

public record TeamId(UUID value) {

    public TeamId {
        Objects.requireNonNull(value, "Team id is required");
    }

    public static TeamId newId() {
        return new TeamId(UUID.randomUUID());
    }
}
