package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.GetCurrentUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.LoginUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.LogoutUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.OAuth2ExchangeUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.RefreshTokenUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.LoginRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.LogoutRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.OAuth2ExchangeRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.RefreshTokenRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.AuthResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.CurrentUserResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.mapper.AuthRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
@Tag(name = "Authentication", description = "Local login, Google OAuth2 exchange, JWT refresh, logout and current user endpoints.")
public class AuthController {

    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;
    private final GetCurrentUserUseCase getCurrentUserUseCase;
    private final OAuth2ExchangeUseCase oauth2ExchangeUseCase;

    public AuthController(
            LoginUseCase loginUseCase,
            RefreshTokenUseCase refreshTokenUseCase,
            LogoutUseCase logoutUseCase,
            GetCurrentUserUseCase getCurrentUserUseCase,
            OAuth2ExchangeUseCase oauth2ExchangeUseCase
    ) {
        this.loginUseCase = loginUseCase;
        this.refreshTokenUseCase = refreshTokenUseCase;
        this.logoutUseCase = logoutUseCase;
        this.getCurrentUserUseCase = getCurrentUserUseCase;
        this.oauth2ExchangeUseCase = oauth2ExchangeUseCase;
    }

    @PostMapping("/login")
    @Operation(summary = "Local email/password login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        var result = loginUseCase.login(AuthRestMapper.toCommand(request, clientIp(servletRequest), servletRequest.getHeader("User-Agent")));
        return ResponseEntity.ok(ApiResponse.ok(AuthRestMapper.toResponse(result)));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate refresh token and issue a new access token")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request, HttpServletRequest servletRequest) {
        var result = refreshTokenUseCase.refresh(AuthRestMapper.toCommand(request, clientIp(servletRequest), servletRequest.getHeader("User-Agent")));
        return ResponseEntity.ok(ApiResponse.ok(AuthRestMapper.toResponse(result)));
    }

    @PostMapping("/oauth2/exchange")
    @Operation(summary = "Exchange a short-lived OAuth2 code for JWT credentials")
    public ResponseEntity<ApiResponse<AuthResponse>> exchangeOAuth2Code(@Valid @RequestBody OAuth2ExchangeRequest request) {
        var result = oauth2ExchangeUseCase.exchange(request.code());
        return ResponseEntity.ok(ApiResponse.ok(AuthRestMapper.toResponse(result)));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout from current session")
    public ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest request, @AuthenticationPrincipal AuthenticatedUser user) {
        logoutUseCase.logout(AuthRestMapper.toCommand(request, user.id().toString(), user.sessionId()));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    @Operation(summary = "Get authenticated user")
    public ResponseEntity<ApiResponse<CurrentUserResponse>> currentUser(@AuthenticationPrincipal AuthenticatedUser user) {
        var result = getCurrentUserUseCase.getCurrentUser(user.id());
        return ResponseEntity.ok(ApiResponse.ok(AuthRestMapper.toResponse(result)));
    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
