package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.LoginCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.AuthResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.TokenResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.mapper.AuthApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.LoginUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.OpaqueTokenGeneratorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.PasswordEncoderPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.SessionStorePort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenGeneratorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenHashingPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.InvalidCredentialsException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.RefreshToken;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.UserSession;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.Email;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class LoginService implements LoginUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenGeneratorPort tokenGenerator;
    private final OpaqueTokenGeneratorPort opaqueTokenGenerator;
    private final TokenHashingPort tokenHashing;
    private final RefreshTokenRepositoryPort refreshTokenRepository;
    private final SessionStorePort sessionStore;
    private final Clock clock;
    private final Duration refreshTokenTtl;

    public LoginService(
            UserRepositoryPort userRepository,
            PasswordEncoderPort passwordEncoder,
            TokenGeneratorPort tokenGenerator,
            OpaqueTokenGeneratorPort opaqueTokenGenerator,
            TokenHashingPort tokenHashing,
            RefreshTokenRepositoryPort refreshTokenRepository,
            SessionStorePort sessionStore,
            Clock clock,
            @Value("${jwt.refresh-token-expiration}") long refreshTokenExpirationMillis
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenGenerator = tokenGenerator;
        this.opaqueTokenGenerator = opaqueTokenGenerator;
        this.tokenHashing = tokenHashing;
        this.refreshTokenRepository = refreshTokenRepository;
        this.sessionStore = sessionStore;
        this.clock = clock;
        this.refreshTokenTtl = Duration.ofMillis(refreshTokenExpirationMillis);
    }

    @Override
    @Transactional
    public AuthResult login(LoginCommand command) {
        User user = userRepository.findByEmail(new Email(command.email()))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials"));

        user.ensureCanAuthenticate();
        if (user.passwordHash() == null || !passwordEncoder.matches(command.password(), user.passwordHash())) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        return createAuthResult(user, command.ipAddress(), command.userAgent());
    }

    AuthResult createAuthResult(User user, String ipAddress, String userAgent) {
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

        userRepository.save(user.markLogin(now));

        return new AuthResult(
                accessToken.token(),
                rawRefreshToken,
                "Bearer",
                accessToken.expiresIn(),
                AuthApplicationMapper.toCurrentUserResult(user)
        );
    }
}
