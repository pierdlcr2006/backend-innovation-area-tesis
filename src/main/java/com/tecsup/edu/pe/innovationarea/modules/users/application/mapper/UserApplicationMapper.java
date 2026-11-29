package com.tecsup.edu.pe.innovationarea.modules.users.application.mapper;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.RoleSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserProfileResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserRole;

import java.util.Set;
import java.util.stream.Collectors;

public final class UserApplicationMapper {

    private UserApplicationMapper() {
    }

    public static UserResult toResult(User user) {
        Set<RoleSummaryResult> roles = user.roles().stream()
                .map(UserApplicationMapper::toRoleSummary)
                .collect(Collectors.toSet());
        return new UserResult(
                user.id().value().toString(),
                user.firstName(),
                user.lastName(),
                user.fullName(),
                user.institutionalEmail().value(),
                user.personalEmail() == null ? null : user.personalEmail().value(),
                user.dni() == null ? null : user.dni().value(),
                user.phone() == null ? null : user.phone().value(),
                user.photoUrl(),
                user.campusCode() == null ? null : user.campusCode().value(),
                user.careerCode() == null ? null : user.careerCode().value(),
                user.areaCode() == null ? null : user.areaCode().value(),
                user.userType().name(),
                user.status().name(),
                user.provider().name(),
                roles,
                user.permissionCodes(),
                user.createdAt(),
                user.updatedAt(),
                user.lastLoginAt()
        );
    }

    public static UserSummaryResult toSummary(User user) {
        return new UserSummaryResult(
                user.id().value().toString(),
                user.fullName(),
                user.institutionalEmail().value(),
                user.campusCode() == null ? null : user.campusCode().value(),
                user.userType().name(),
                user.status().name(),
                user.roles().stream().map(UserRole::code).collect(Collectors.toSet())
        );
    }

    public static UserProfileResult toProfile(User user) {
        Set<RoleSummaryResult> roles = user.roles().stream()
                .filter(UserRole::active)
                .map(UserApplicationMapper::toRoleSummary)
                .collect(Collectors.toSet());
        return new UserProfileResult(
                user.id().value().toString(),
                user.firstName(),
                user.lastName(),
                user.fullName(),
                user.institutionalEmail().value(),
                user.personalEmail() == null ? null : user.personalEmail().value(),
                user.dni() == null ? null : user.dni().value(),
                user.phone() == null ? null : user.phone().value(),
                user.photoUrl(),
                user.campusCode() == null ? null : user.campusCode().value(),
                user.careerCode() == null ? null : user.careerCode().value(),
                user.areaCode() == null ? null : user.areaCode().value(),
                user.userType().name(),
                user.status().name(),
                user.provider().name(),
                roles,
                user.permissionCodes(),
                user.createdAt(),
                user.updatedAt(),
                user.lastLoginAt()
        );
    }

    public static PagedResult<UserSummaryResult> toSummaryPage(PagedResult<User> users) {
        return new PagedResult<>(
                users.content().stream().map(UserApplicationMapper::toSummary).toList(),
                users.page(),
                users.size(),
                users.totalElements(),
                users.totalPages(),
                users.first(),
                users.last()
        );
    }

    private static RoleSummaryResult toRoleSummary(UserRole role) {
        return new RoleSummaryResult(role.code(), role.name(), role.permissions());
    }
}
