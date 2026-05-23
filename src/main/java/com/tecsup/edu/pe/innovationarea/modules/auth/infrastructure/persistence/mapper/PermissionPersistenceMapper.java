package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.mapper;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Permission;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.PermissionCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.PermissionJpaEntity;

public final class PermissionPersistenceMapper {

    private PermissionPersistenceMapper() {
    }

    public static Permission toDomain(PermissionJpaEntity entity) {
        return new Permission(
                entity.getId(),
                new PermissionCode(entity.getCode()),
                entity.getModule(),
                entity.getDescription(),
                entity.isActive()
        );
    }
}
