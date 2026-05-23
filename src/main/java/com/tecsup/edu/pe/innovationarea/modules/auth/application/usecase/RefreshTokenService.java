package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.RefreshTokenCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.AuthResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.TokenResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.mapper.AuthApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.RefreshTokenUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.OpaqueTokenGeneratorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.SessionStorePort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenGeneratorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenHashingPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.InvalidCredentialsException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.TokenExpiredException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.RefreshToken;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.UserSession;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
public class RefreshTokenService implements RefreshTokenUseCase {

    private final RefreshTokenRepositoryPort refreshTokenRepository;
    private final UserRepositoryPort userRepository;
    private final SessionStorePort sessionStore;
    private final TokenGeneratorPort tokenGenerator;
    private final OpaqueTokenGeneratorPort opaqueTokenGenerator;
    private final TokenHashingPort tokenHashing;
    private final Clock clock;
    private final Duration refreshTokenTtl;

    public RefreshTokenService(
            RefreshTokenRepositoryPort refreshTokenRepository,
            UserRepositoryPort userRepository,
            SessionStorePort sessionStore,
            TokenGeneratorPort tokenGenerator,
            OpaqueTokenGeneratorPort opaqueTokenGenerator,
            TokenHashingPort tokenHashing,
            Clock clock,
            @Value("${jwt.refresh-token-expiration}") long refreshTokenExpirationMillis
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.sessionStore = sessionStore;
        this.tokenGenerator = tokenGenerator;
        this.opaqueTokenGenerator = opaqueTokenGenerator;
        this.tokenHashing = tokenHashing;
        this.clock = clock;
        this.refreshTokenTtl = Duration.ofMillis(refreshTokenExpirationMillis);
    }

    @Override
    @Transactional
    public AuthResult refresh(RefreshTokenCommand command) {
        Instant now = clock.instant();
        RefreshToken currentRefreshToken = refreshTokenRepository.findByTokenHash(tokenHashing.hash(command.refreshToken()))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid refresh token"));

        if (!currentRefreshToken.activeAt(now)) {
            throw new TokenExpiredException("Refresh token is expired or revoked");
        }

        if (!sessionStore.isActive(currentRefreshToken.sessionId())) {
            throw new InvalidCredentialsException("Session is no longer active");
        }

        User user = userRepository.findById(currentRefreshToken.userId().value())
                .orElseThrow(() -> new ResourceNotFoundException("AUTH_USER_NOT_FOUND", "User was not found"));
        user.ensureCanAuthenticate();

        refreshTokenRepository.save(currentRefreshToken.revoke(now));
        String nextRefreshToken = opaqueTokenGenerator.generate();
        Instant refreshExpiresAt = now.plus(refreshTokenTtl);
        refreshTokenRepository.save(RefreshToken.create(
                user.id(),
                currentRefreshToken.sessionId(),
                tokenHashing.hash(nextRefreshToken),
                refreshExpiresAt,
                now,
                command.ipAddress(),
                command.userAgent()
        ));

        sessionStore.store(new UserSession(
                currentRefreshToken.sessionId(),
                user.id(),
                user.email().value(),
                user.roleCodes(),
                user.permissionCodes(),
                command.ipAddress(),
                command.userAgent(),
                now,
                refreshExpiresAt,
                true
        ));

        TokenResult accessToken = tokenGenerator.generateAccessToken(user, currentRefreshToken.sessionId());
        return new AuthResult(
                accessToken.token(),
                nextRefreshToken,
                "Bearer",
                accessToken.expiresIn(),
                AuthApplicationMapper.toCurrentUserResult(user)
        );
    }
}
