package com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

public record ProjectId(UUID value) {

    public ProjectId {
        Objects.requireNonNull(value, "Project id is required");
    }
}
