package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.GetUserProfileUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.UpdateUserProfileUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request.UpdateUserRequest;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.UserProfileResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.mapper.UserRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/users/me/profile")
@Tag(name = "User Profile", description = "Authenticated institutional user profile endpoints.")
public class UserProfileController {

    private final GetUserProfileUseCase getUserProfileUseCase;
    private final UpdateUserProfileUseCase updateUserProfileUseCase;

    public UserProfileController(GetUserProfileUseCase getUserProfileUseCase, UpdateUserProfileUseCase updateUserProfileUseCase) {
        this.getUserProfileUseCase = getUserProfileUseCase;
        this.updateUserProfileUseCase = updateUserProfileUseCase;
    }

    @GetMapping
    @Operation(summary = "Get current institutional profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> profile(@AuthenticationPrincipal AuthenticatedUser user) {
        var result = getUserProfileUseCase.getProfile(user.id());
        return ResponseEntity.ok(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }

    @PutMapping
    @Operation(summary = "Update current institutional profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(@Valid @RequestBody UpdateUserRequest request, @AuthenticationPrincipal AuthenticatedUser user) {
        var result = updateUserProfileUseCase.updateProfile(UserRestMapper.toCommand(user.id(), request, user.id()));
        return ResponseEntity.ok(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }
}
