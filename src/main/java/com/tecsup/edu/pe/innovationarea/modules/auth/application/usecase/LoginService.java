package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.LoginCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.AuthResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.LoginUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaChallengeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSettingsRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.PasswordEncoderPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.config.AuthApplicationProperties;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.InvalidCredentialsException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.MfaChallenge;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.service.MfaPolicy;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.Email;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
public class LoginService implements LoginUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final MfaSettingsRepositoryPort mfaSettingsRepository;
    private final MfaChallengeRepositoryPort mfaChallengeRepository;
    private final AuthTokenIssuer authTokenIssuer;
    private final Clock clock;
    private final Duration mfaChallengeTtl;
    private final AuthApplicationProperties authProperties;
    private final MfaPolicy mfaPolicy = new MfaPolicy();

    public LoginService(
            UserRepositoryPort userRepository,
            PasswordEncoderPort passwordEncoder,
            MfaSettingsRepositoryPort mfaSettingsRepository,
            MfaChallengeRepositoryPort mfaChallengeRepository,
            AuthTokenIssuer authTokenIssuer,
            Clock clock,
            AuthApplicationProperties authProperties
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.mfaSettingsRepository = mfaSettingsRepository;
        this.mfaChallengeRepository = mfaChallengeRepository;
        this.authTokenIssuer = authTokenIssuer;
        this.clock = clock;
        this.authProperties = authProperties;
        this.mfaChallengeTtl = Duration.ofMinutes(authProperties.mfa().challengeTtlMinutes());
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

        if (mfaPolicy.shouldChallenge(mfaSettingsRepository.findByUserId(user.id().value()), authProperties.mfa().enabled())) {
            Instant now = clock.instant();
            MfaChallenge challenge = MfaChallenge.create(user.id(), now.plus(mfaChallengeTtl), now);
            mfaChallengeRepository.save(challenge);
            return AuthResult.mfaRequired(challenge.id(), challenge.expiresAt());
        }

        return authTokenIssuer.issue(user, command.ipAddress(), command.userAgent());
    }
}
