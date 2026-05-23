package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.GetCurrentUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.CurrentUserResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.mapper.AuthRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/users")
@Tag(name = "Users", description = "Authenticated user profile endpoints.")
public class UserController {

    private final GetCurrentUserUseCase getCurrentUserUseCase;

    public UserController(GetCurrentUserUseCase getCurrentUserUseCase) {
        this.getCurrentUserUseCase = getCurrentUserUseCase;
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<ApiResponse<CurrentUserResponse>> me(@AuthenticationPrincipal AuthenticatedUser user) {
        var result = getCurrentUserUseCase.getCurrentUser(user.id());
        return ResponseEntity.ok(ApiResponse.ok(AuthRestMapper.toResponse(result)));
    }
}
