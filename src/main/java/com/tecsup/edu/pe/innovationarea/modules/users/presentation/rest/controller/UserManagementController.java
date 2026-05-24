package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.ChangeUserStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.CreateUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.GetUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.SearchUsersUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.UpdateUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request.ChangeUserStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request.CreateUserRequest;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request.UpdateUserRequest;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.UserResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.UserSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.mapper.UserRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/users")
@Tag(name = "User Management", description = "Institutional user administration, search, status and profile management.")
public class UserManagementController {

    private final CreateUserUseCase createUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final GetUserUseCase getUserUseCase;
    private final SearchUsersUseCase searchUsersUseCase;
    private final ChangeUserStatusUseCase changeUserStatusUseCase;

    public UserManagementController(CreateUserUseCase createUserUseCase, UpdateUserUseCase updateUserUseCase, GetUserUseCase getUserUseCase, SearchUsersUseCase searchUsersUseCase, ChangeUserStatusUseCase changeUserStatusUseCase) {
        this.createUserUseCase = createUserUseCase;
        this.updateUserUseCase = updateUserUseCase;
        this.getUserUseCase = getUserUseCase;
        this.searchUsersUseCase = searchUsersUseCase;
        this.changeUserStatusUseCase = changeUserStatusUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('USER_READ')")
    @Operation(summary = "Search users with pagination")
    public ResponseEntity<ApiResponse<PageResponse<UserSummaryResponse>>> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String campusCode,
            @RequestParam(required = false) String careerCode,
            @RequestParam(required = false) String areaCode,
            @RequestParam(required = false) String roleCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "lastName,asc") String sort
    ) {
        var result = searchUsersUseCase.search(UserRestMapper.toQuery(search, userType, status, campusCode, careerCode, areaCode, roleCode, page, size, sort));
        return ResponseEntity.ok(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('USER_CREATE')")
    @Operation(summary = "Create institutional user")
    public ResponseEntity<ApiResponse<UserResponse>> create(@Valid @RequestBody CreateUserRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createUserUseCase.create(UserRestMapper.toCommand(request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }

    @GetMapping("/{userId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('USER_READ')")
    @Operation(summary = "Get user by id")
    public ResponseEntity<ApiResponse<UserResponse>> getById(@PathVariable UUID userId) {
        var result = getUserUseCase.getById(userId);
        return ResponseEntity.ok(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }

    @PutMapping("/{userId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('USER_UPDATE')")
    @Operation(summary = "Update institutional user")
    public ResponseEntity<ApiResponse<UserResponse>> update(@PathVariable UUID userId, @Valid @RequestBody UpdateUserRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = updateUserUseCase.update(UserRestMapper.toCommand(userId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }

    @PatchMapping("/{userId:[0-9a-fA-F\\-]{36}}/status")
    @PreAuthorize("hasAnyAuthority('USER_UPDATE','USER_DISABLE')")
    @Operation(summary = "Change user status")
    public ResponseEntity<ApiResponse<UserResponse>> changeStatus(@PathVariable UUID userId, @Valid @RequestBody ChangeUserStatusRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = changeUserStatusUseCase.changeStatus(UserRestMapper.toCommand(userId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }
}
