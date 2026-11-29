package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.mapper;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.AssignRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.ChangeUserStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.CreateUserCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.RemoveRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.UpdateMyProfileCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.UpdateUserCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.query.SearchUsersQuery;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.RoleSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserProfileResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request.AssignRoleRequest;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request.ChangeUserStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request.CreateUserRequest;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request.UpdateMyProfileRequest;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request.UpdateUserRequest;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.RoleSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.UserProfileResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.UserResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.UserSummaryResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;

import java.util.UUID;
import java.util.stream.Collectors;

public final class UserRestMapper {

    private UserRestMapper() {
    }

    public static CreateUserCommand toCommand(CreateUserRequest request, UUID actorId) {
        return new CreateUserCommand(
                request.firstName(),
                request.lastName(),
                request.institutionalEmail(),
                request.personalEmail(),
                request.dni(),
                request.phone(),
                request.photoUrl(),
                request.campusCode(),
                request.careerCode(),
                request.areaCode(),
                request.userType(),
                request.status(),
                request.provider(),
                actorId
        );
    }

    public static UpdateUserCommand toCommand(UUID userId, UpdateUserRequest request, UUID actorId) {
        return new UpdateUserCommand(
                userId,
                request.firstName(),
                request.lastName(),
                request.personalEmail(),
                request.dni(),
                request.phone(),
                request.photoUrl(),
                request.campusCode(),
                request.careerCode(),
                request.areaCode(),
                request.userType(),
                actorId
        );
    }

    public static UpdateMyProfileCommand toCommand(UUID userId, UpdateMyProfileRequest request) {
        return new UpdateMyProfileCommand(
                userId,
                request.firstName(),
                request.lastName(),
                request.personalEmail(),
                request.phone(),
                request.photoUrl()
        );
    }

    public static ChangeUserStatusCommand toCommand(UUID userId, ChangeUserStatusRequest request, UUID actorId) {
        return new ChangeUserStatusCommand(userId, request.status(), actorId);
    }

    public static AssignRoleCommand toCommand(UUID userId, AssignRoleRequest request, UUID actorId) {
        return new AssignRoleCommand(userId, request.roleCode(), actorId);
    }

    public static RemoveRoleCommand toRemoveRoleCommand(UUID userId, String roleCode, UUID actorId) {
        return new RemoveRoleCommand(userId, roleCode, actorId);
    }

    public static SearchUsersQuery toQuery(String search, String userType, String status, String campusCode, String careerCode, String areaCode, String roleCode, int page, int size, String sort) {
        return new SearchUsersQuery(search, userType, status, campusCode, careerCode, areaCode, roleCode, page, size, sort);
    }

    public static UserResponse toResponse(UserResult result) {
        return new UserResponse(
                result.id(),
                result.firstName(),
                result.lastName(),
                result.fullName(),
                result.institutionalEmail(),
                result.personalEmail(),
                result.dni(),
                result.phone(),
                result.photoUrl(),
                result.campusCode(),
                result.careerCode(),
                result.areaCode(),
                result.userType(),
                result.status(),
                result.provider(),
                result.roles().stream().map(UserRestMapper::toResponse).collect(Collectors.toSet()),
                result.permissions(),
                result.createdAt(),
                result.updatedAt(),
                result.lastLoginAt()
        );
    }

    public static UserProfileResponse toResponse(UserProfileResult result) {
        return new UserProfileResponse(
                result.id(),
                result.firstName(),
                result.lastName(),
                result.fullName(),
                result.institutionalEmail(),
                result.personalEmail(),
                result.dni(),
                result.phone(),
                result.photoUrl(),
                result.campusCode(),
                result.careerCode(),
                result.areaCode(),
                result.userType(),
                result.status(),
                result.provider(),
                result.roles().stream().map(UserRestMapper::toResponse).collect(Collectors.toSet()),
                result.permissions(),
                result.createdAt(),
                result.updatedAt(),
                result.lastLoginAt()
        );
    }

    public static UserSummaryResponse toResponse(UserSummaryResult result) {
        return new UserSummaryResponse(
                result.id(),
                result.fullName(),
                result.institutionalEmail(),
                result.campusCode(),
                result.userType(),
                result.status(),
                result.roles()
        );
    }

    public static PageResponse<UserSummaryResponse> toResponse(PagedResult<UserSummaryResult> result) {
        return new PageResponse<>(
                result.content().stream().map(UserRestMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.first(),
                result.last()
        );
    }

    private static RoleSummaryResponse toResponse(RoleSummaryResult result) {
        return new RoleSummaryResponse(result.code(), result.name(), result.permissions());
    }
}
