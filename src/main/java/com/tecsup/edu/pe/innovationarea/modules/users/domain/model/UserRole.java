package com.tecsup.edu.pe.innovationarea.modules.users.domain.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class UserRole {

    private final UUID id;
    private final String code;
    private final String name;
    private final boolean active;
    private final Set<String> permissions;

    public UserRole(UUID id, String code, String name, boolean active, Set<String> permissions) {
        this.id = Objects.requireNonNull(id, "Role id is required");
        this.code = Objects.requireNonNull(code, "Role code is required");
        this.name = Objects.requireNonNull(name, "Role name is required");
        this.active = active;
        this.permissions = new HashSet<>(Objects.requireNonNullElse(permissions, Set.of()));
    }

    public UUID id() {
        return id;
    }

    public String code() {
        return code;
    }

    public String name() {
        return name;
    }

    public boolean active() {
        return active;
    }

    public Set<String> permissions() {
        return Collections.unmodifiableSet(permissions);
    }
}
