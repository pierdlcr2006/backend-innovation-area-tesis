package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.mapper;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Role;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.RoleJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.UserJpaEntity;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class UserPersistenceMapper {

    private UserPersistenceMapper() {
    }

    public static User toDomain(UserJpaEntity entity) {
        Set<Role> roles = entity.getRoles().stream()
                .map(RolePersistenceMapper::toDomain)
                .collect(Collectors.toSet());

        return new User(
                new UserId(entity.getId()),
                new Email(entity.getEmail()),
                entity.getPasswordHash(),
                entity.getFullName(),
                entity.getProvider(),
                entity.getProviderId(),
                entity.getStatus(),
                roles,
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getLastLoginAt()
        );
    }

    public static UserJpaEntity toEntity(User user, Set<RoleJpaEntity> availableRoles) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.setId(user.id().value());
        entity.setEmail(user.email().value());
        entity.setPasswordHash(user.passwordHash());
        entity.setFullName(user.fullName());
        entity.setProvider(user.provider());
        entity.setProviderId(user.providerId());
        entity.setStatus(user.status());
        entity.setCreatedAt(user.createdAt());
        entity.setUpdatedAt(user.updatedAt());
        entity.setLastLoginAt(user.lastLoginAt());

        Map<UUID, RoleJpaEntity> roleById = availableRoles.stream()
                .collect(Collectors.toMap(RoleJpaEntity::getId, Function.identity()));
        entity.setRoles(user.roles().stream()
                .map(role -> roleById.get(role.id()))
                .collect(Collectors.toSet()));
        return entity;
    }
}
