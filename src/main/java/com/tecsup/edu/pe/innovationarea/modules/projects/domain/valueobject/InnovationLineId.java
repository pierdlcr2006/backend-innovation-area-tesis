package com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

public record InnovationLineId(UUID value) {

    public InnovationLineId {
        Objects.requireNonNull(value, "Innovation line id is required");
    }
}
