package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.mapper;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Permission;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Role;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.RoleJpaEntity;

import java.util.Set;
import java.util.stream.Collectors;

public final class RolePersistenceMapper {

    private RolePersistenceMapper() {
    }

    public static Role toDomain(RoleJpaEntity entity) {
        Set<Permission> permissions = entity.getPermissions().stream()
                .map(PermissionPersistenceMapper::toDomain)
                .collect(Collectors.toSet());

        return new Role(
                entity.getId(),
                new RoleCode(entity.getCode()),
                entity.getName(),
                entity.getDescription(),
                entity.isActive(),
                permissions
        );
    }
}
