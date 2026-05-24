package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity(name = "UserManagementPermissionJpaEntity")
@Table(name = "permissions", schema = "auth")
public class UserManagementPermissionJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 80)
    private String code;

    @Column(nullable = false, length = 80)
    private String module;

    @Column(length = 250)
    private String description;

    @Column(nullable = false)
    private boolean active;

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getModule() {
        return module;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }
}
