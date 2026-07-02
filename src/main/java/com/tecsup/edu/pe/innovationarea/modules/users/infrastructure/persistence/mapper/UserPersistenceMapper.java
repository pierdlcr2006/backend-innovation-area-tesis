package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.mapper;

import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserRole;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.AreaCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Dni;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.PhoneNumber;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.entity.UserManagementRoleJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.entity.UserManagementUserJpaEntity;

import java.util.Set;
import java.util.stream.Collectors;

public final class UserPersistenceMapper {

    private UserPersistenceMapper() {
    }

    public static User toDomain(UserManagementUserJpaEntity entity) {
        return new User(
                new UserId(entity.getId()),
                firstName(entity),
                lastName(entity),
                new Email(entity.getEmail()),
                entity.getPasswordHash(),
                optionalEmail(entity.getPersonalEmail()),
                entity.getDni() == null ? null : new Dni(entity.getDni()),
                entity.getPhone() == null ? null : new PhoneNumber(entity.getPhone()),
                entity.getPhotoUrl(),
                new CampusCode(entity.getCampusCode()),
                new CareerCode(entity.getCareerCode()),
                new AreaCode(entity.getAreaCode()),
                entity.getUserType(),
                entity.getStatus(),
                entity.getProvider(),
                entity.getProviderId(),
                entity.getRoles().stream().map(UserPersistenceMapper::toDomainRole).collect(Collectors.toSet()),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getLastLoginAt()
        );
    }

    public static UserManagementUserJpaEntity newEntity(User user) {
        UserManagementUserJpaEntity entity = new UserManagementUserJpaEntity();
        entity.setId(user.id().value());
        entity.setEmail(user.institutionalEmail().value());
        entity.setCreatedAt(user.createdAt());
        entity.setProvider(user.provider());
        entity.setStatus(user.status());
        applyMutableFields(entity, user);
        return entity;
    }

    public static void applyMutableFields(UserManagementUserJpaEntity entity, User user) {
        entity.setFirstName(user.firstName());
        entity.setLastName(user.lastName());
        entity.setFullName(user.fullName());
        entity.setPersonalEmail(user.personalEmail() == null ? null : user.personalEmail().value());
        entity.setDni(user.dni() == null ? null : user.dni().value());
        entity.setPhone(user.phone() == null ? null : user.phone().value());
        entity.setPhotoUrl(user.photoUrl());
        entity.setCampusCode(user.campusCode() == null ? null : user.campusCode().value());
        entity.setCareerCode(user.careerCode() == null ? null : user.careerCode().value());
        entity.setAreaCode(user.areaCode() == null ? null : user.areaCode().value());
        entity.setUserType(user.userType());
        entity.setStatus(user.status());
        entity.setProvider(user.provider());
        entity.setProviderId(user.providerId());
        entity.setUpdatedAt(user.updatedAt());
        entity.setLastLoginAt(user.lastLoginAt());
    }

    private static UserRole toDomainRole(UserManagementRoleJpaEntity role) {
        Set<String> permissions = role.getPermissions().stream()
                .filter(permission -> permission.isActive())
                .map(permission -> permission.getCode())
                .collect(Collectors.toSet());
        return new UserRole(role.getId(), role.getCode(), role.getName(), role.isActive(), permissions);
    }

    private static Email optionalEmail(String value) {
        return value == null || value.isBlank() ? null : new Email(value);
    }

    private static String firstName(UserManagementUserJpaEntity entity) {
        if (entity.getFirstName() != null && !entity.getFirstName().isBlank() && !"N/A".equals(entity.getFirstName())) {
            return entity.getFirstName();
        }
        String fullName = entity.getFullName();
        if (fullName != null && !fullName.isBlank()) {
            return fullName.trim().split("\\s+")[0];
        }
        return entity.getEmail().split("@")[0];
    }

    private static String lastName(UserManagementUserJpaEntity entity) {
        if (entity.getLastName() != null && !entity.getLastName().isBlank() && !"N/A".equals(entity.getLastName())) {
            return entity.getLastName();
        }
        String fullName = entity.getFullName();
        if (fullName != null && fullName.trim().contains(" ")) {
            return fullName.trim().substring(fullName.trim().indexOf(' ') + 1);
        }
        return "N/A";
    }
}
