package com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

public record InvitationId(UUID value) {

    public InvitationId {
        Objects.requireNonNull(value, "Invitation id is required");
    }

    public static InvitationId newId() {
        return new InvitationId(UUID.randomUUID());
    }
}
