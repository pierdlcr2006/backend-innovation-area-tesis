package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.AuthResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.TokenResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.mapper.AuthApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.OpaqueTokenGeneratorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.SessionStorePort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenGeneratorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenHashingPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.RefreshToken;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.UserSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class AuthTokenIssuer {

    private final TokenGeneratorPort tokenGenerator;
    private final OpaqueTokenGeneratorPort opaqueTokenGenerator;
    private final TokenHashingPort tokenHashing;
    private final RefreshTokenRepositoryPort refreshTokenRepository;
    private final SessionStorePort sessionStore;
    private final UserRepositoryPort userRepository;
    private final Clock clock;
    private final Duration refreshTokenTtl;

    public AuthTokenIssuer(
            TokenGeneratorPort tokenGenerator,
            OpaqueTokenGeneratorPort opaqueTokenGenerator,
            TokenHashingPort tokenHashing,
            RefreshTokenRepositoryPort refreshTokenRepository,
            SessionStorePort sessionStore,
            UserRepositoryPort userRepository,
            Clock clock,
            @Value("${jwt.refresh-token-expiration}") long refreshTokenExpirationMillis
    ) {
        this.tokenGenerator = tokenGenerator;
        this.opaqueTokenGenerator = opaqueTokenGenerator;
        this.tokenHashing = tokenHashing;
        this.refreshTokenRepository = refreshTokenRepository;
        this.sessionStore = sessionStore;
        this.userRepository = userRepository;
        this.clock = clock;
        this.refreshTokenTtl = Duration.ofMillis(refreshTokenExpirationMillis);
    }

    public AuthResult issue(User user, String ipAddress, String userAgent) {
        Instant now = clock.instant();
        String sessionId = UUID.randomUUID().toString();
        TokenResult accessToken = tokenGenerator.generateAccessToken(user, sessionId);
        String rawRefreshToken = opaqueTokenGenerator.generate();
        Instant refreshExpiresAt = now.plus(refreshTokenTtl);

        refreshTokenRepository.save(RefreshToken.create(
                user.id(),
                sessionId,
                tokenHashing.hash(rawRefreshToken),
                refreshExpiresAt,
                now,
                ipAddress,
                userAgent
        ));

        sessionStore.store(new UserSession(
                sessionId,
                user.id(),
                user.email().value(),
                user.roleCodes(),
                user.permissionCodes(),
                ipAddress,
                userAgent,
                now,
                refreshExpiresAt,
                true
        ));

        User loggedUser = userRepository.save(user.markLogin(now));
        return AuthResult.authenticated(
                accessToken.token(),
                rawRefreshToken,
                accessToken.expiresIn(),
                AuthApplicationMapper.toCurrentUserResult(loggedUser)
        );
    }
}
