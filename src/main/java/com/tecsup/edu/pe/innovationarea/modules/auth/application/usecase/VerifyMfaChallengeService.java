package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.config.AuthApplicationProperties;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.VerifyMfaChallengeCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.AuthResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.VerifyMfaChallengeUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaChallengeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaRecoveryCodeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSecretProtectorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSettingsRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaTotpPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenHashingPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.MfaChallenge;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class VerifyMfaChallengeService implements VerifyMfaChallengeUseCase {

    private final MfaChallengeRepositoryPort challengeRepository;
    private final MfaSettingsRepositoryPort settingsRepository;
    private final MfaRecoveryCodeRepositoryPort recoveryCodeRepository;
    private final UserRepositoryPort userRepository;
    private final MfaSecretProtectorPort secretProtector;
    private final MfaTotpPort totp;
    private final TokenHashingPort tokenHashing;
    private final AuthTokenIssuer authTokenIssuer;
    private final AuthApplicationProperties authProperties;
    private final Clock clock;

    public VerifyMfaChallengeService(
            MfaChallengeRepositoryPort challengeRepository,
            MfaSettingsRepositoryPort settingsRepository,
            MfaRecoveryCodeRepositoryPort recoveryCodeRepository,
            UserRepositoryPort userRepository,
            MfaSecretProtectorPort secretProtector,
            MfaTotpPort totp,
            TokenHashingPort tokenHashing,
            AuthTokenIssuer authTokenIssuer,
            AuthApplicationProperties authProperties,
            Clock clock
    ) {
        this.challengeRepository = challengeRepository;
        this.settingsRepository = settingsRepository;
        this.recoveryCodeRepository = recoveryCodeRepository;
        this.userRepository = userRepository;
        this.secretProtector = secretProtector;
        this.totp = totp;
        this.tokenHashing = tokenHashing;
        this.authTokenIssuer = authTokenIssuer;
        this.authProperties = authProperties;
        this.clock = clock;
    }

    @Override
    @Transactional
    public AuthResult verify(VerifyMfaChallengeCommand command) {
        var now = clock.instant();
        MfaChallenge challenge = challengeRepository.findById(command.challengeId())
                .orElseThrow(() -> new BusinessException("AUTH_MFA_CHALLENGE_NOT_FOUND", "MFA challenge was not found"));

        try {
            challenge.ensureUsable(now, authProperties.mfa().maxAttempts());
        } catch (BusinessException exception) {
            if ("AUTH_MFA_CHALLENGE_EXPIRED".equals(exception.code())) {
                challengeRepository.save(challenge.expire());
            }
            throw exception;
        }

        var settings = settingsRepository.findByUserId(challenge.userId().value())
                .filter(value -> value.verified())
                .orElseThrow(() -> new BusinessException("AUTH_MFA_NOT_ENABLED", "MFA is not enabled"));

        if (!validTotp(settings.encryptedSecret(), command.code()) && !validRecoveryCode(challenge, command.code())) {
            challengeRepository.save(challenge.fail(now, authProperties.mfa().maxAttempts()));
            throw new BusinessException("AUTH_MFA_INVALID_CODE", "Invalid MFA code");
        }

        challengeRepository.save(challenge.verify(now));
        var user = userRepository.findById(challenge.userId().value())
                .orElseThrow(() -> new ResourceNotFoundException("AUTH_USER_NOT_FOUND", "User was not found"));
        user.ensureCanAuthenticate();
        return authTokenIssuer.issue(user, command.ipAddress(), command.userAgent());
    }

    private boolean validTotp(String encryptedSecret, String code) {
        return totp.verify(secretProtector.reveal(encryptedSecret), code);
    }

    private boolean validRecoveryCode(MfaChallenge challenge, String code) {
        String codeHash = tokenHashing.hash(VerifyMfaSetupService.normalizeRecoveryCode(code));
        var match = recoveryCodeRepository.findUnusedByUserId(challenge.userId().value()).stream()
                .filter(recoveryCode -> recoveryCode.codeHash().equals(codeHash))
                .findFirst();
        match.ifPresent(recoveryCode -> recoveryCodeRepository.markUsed(recoveryCode.id(), clock.instant()));
        return match.isPresent();
    }
}
