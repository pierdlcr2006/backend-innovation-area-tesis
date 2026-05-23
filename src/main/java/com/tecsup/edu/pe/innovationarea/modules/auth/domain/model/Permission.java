package com.tecsup.edu.pe.innovationarea.modules.auth.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.PermissionCode;

import java.util.Objects;
import java.util.UUID;

public class Permission {

    private final UUID id;
    private final PermissionCode code;
    private final String module;
    private final String description;
    private final boolean active;

    public Permission(UUID id, PermissionCode code, String module, String description, boolean active) {
        this.id = Objects.requireNonNull(id, "Permission id is required");
        this.code = Objects.requireNonNull(code, "Permission code is required");
        this.module = Objects.requireNonNull(module, "Permission module is required");
        this.description = description;
        this.active = active;
    }

    public UUID id() {
        return id;
    }

    public PermissionCode code() {
        return code;
    }

    public String module() {
        return module;
    }

    public String description() {
        return description;
    }

    public boolean active() {
        return active;
    }
}
