package com.tecsup.edu.pe.innovationarea.modules.auth.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class Role {

    private final UUID id;
    private final RoleCode code;
    private final String name;
    private final String description;
    private final boolean active;
    private final Set<Permission> permissions;

    public Role(UUID id, RoleCode code, String name, String description, boolean active, Set<Permission> permissions) {
        this.id = Objects.requireNonNull(id, "Role id is required");
        this.code = Objects.requireNonNull(code, "Role code is required");
        this.name = Objects.requireNonNull(name, "Role name is required");
        this.description = description;
        this.active = active;
        this.permissions = new HashSet<>(Objects.requireNonNullElse(permissions, Set.of()));
    }

    public UUID id() {
        return id;
    }

    public RoleCode code() {
        return code;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public boolean active() {
        return active;
    }

    public Set<Permission> permissions() {
        return Collections.unmodifiableSet(permissions);
    }
}
