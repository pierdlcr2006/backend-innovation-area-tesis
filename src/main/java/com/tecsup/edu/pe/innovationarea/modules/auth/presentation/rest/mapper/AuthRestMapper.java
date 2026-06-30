package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.mapper;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.LoginCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.LogoutCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.RefreshTokenCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.AuthResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.CurrentUserResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.LoginRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.LogoutRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.RefreshTokenRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.AuthResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.CurrentUserResponse;

public final class AuthRestMapper {

    private AuthRestMapper() {
    }

    public static LoginCommand toCommand(LoginRequest request, String ipAddress, String userAgent) {
        return new LoginCommand(request.email(), request.password(), ipAddress, userAgent);
    }

    public static RefreshTokenCommand toCommand(RefreshTokenRequest request, String ipAddress, String userAgent) {
        return new RefreshTokenCommand(request.refreshToken(), ipAddress, userAgent);
    }

    public static LogoutCommand toCommand(LogoutRequest request, String userId, String sessionId) {
        return new LogoutCommand(userId, sessionId, request.refreshToken());
    }

    public static AuthResponse toResponse(AuthResult result) {
        return new AuthResponse(
                result.accessToken(),
                result.refreshToken(),
                result.tokenType(),
                result.expiresIn(),
                result.user() == null ? null : toResponse(result.user()),
                result.mfaRequired(),
                result.mfaChallengeId(),
                result.mfaExpiresAt()
        );
    }

    public static CurrentUserResponse toResponse(CurrentUserResult result) {
        return new CurrentUserResponse(
                result.id(),
                result.email(),
                result.fullName(),
                result.roles(),
                result.permissions()
        );
    }
}
