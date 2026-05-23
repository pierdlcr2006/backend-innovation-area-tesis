package com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject;

import java.util.Objects;

public record RoleCode(String value) {

    public RoleCode {
        Objects.requireNonNull(value, "Role code is required");
        value = value.trim().toUpperCase();
        if (value.isBlank()) {
            throw new IllegalArgumentException("Role code cannot be blank");
        }
    }
}
