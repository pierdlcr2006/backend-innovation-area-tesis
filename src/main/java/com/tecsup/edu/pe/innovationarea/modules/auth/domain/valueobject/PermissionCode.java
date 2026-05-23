package com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject;

import java.util.Objects;

public record PermissionCode(String value) {

    public PermissionCode {
        Objects.requireNonNull(value, "Permission code is required");
        value = value.trim().toUpperCase();
        if (value.isBlank()) {
            throw new IllegalArgumentException("Permission code cannot be blank");
        }
    }
}
