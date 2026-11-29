package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.config.AuthApplicationProperties;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.SetupMfaCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.MfaSetupResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.SetupMfaUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSecretGeneratorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSecretProtectorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSettingsRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaTotpPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.MfaSettings;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class SetupMfaService implements SetupMfaUseCase {

    private final UserRepositoryPort userRepository;
    private final MfaSettingsRepositoryPort mfaSettingsRepository;
    private final MfaSecretGeneratorPort secretGenerator;
    private final MfaSecretProtectorPort secretProtector;
    private final MfaTotpPort totp;
    private final AuthApplicationProperties authProperties;
    private final Clock clock;

    public SetupMfaService(
            UserRepositoryPort userRepository,
            MfaSettingsRepositoryPort mfaSettingsRepository,
            MfaSecretGeneratorPort secretGenerator,
            MfaSecretProtectorPort secretProtector,
            MfaTotpPort totp,
            AuthApplicationProperties authProperties,
            Clock clock
    ) {
        this.userRepository = userRepository;
        this.mfaSettingsRepository = mfaSettingsRepository;
        this.secretGenerator = secretGenerator;
        this.secretProtector = secretProtector;
        this.totp = totp;
        this.authProperties = authProperties;
        this.clock = clock;
    }

    @Override
    @Transactional
    public MfaSetupResult setup(SetupMfaCommand command) {
        if (!authProperties.mfa().enabled()) {
            throw new BusinessException("AUTH_MFA_DISABLED", "MFA is disabled");
        }

        var user = userRepository.findById(command.actorId())
                .orElseThrow(() -> new ResourceNotFoundException("AUTH_USER_NOT_FOUND", "User was not found"));
        user.ensureCanAuthenticate();

        mfaSettingsRepository.findByUserId(user.id().value())
                .filter(MfaSettings::verified)
                .ifPresent(settings -> {
                    throw new BusinessException("AUTH_MFA_ALREADY_ENABLED", "MFA is already enabled");
                });

        String secret = secretGenerator.generateBase32Secret();
        mfaSettingsRepository.save(MfaSettings.unverifiedTotp(user.id(), secretProtector.protect(secret), clock.instant()));
        return new MfaSetupResult(secret, totp.otpauthUri(authProperties.mfa().issuer(), user.email().value(), secret));
    }
}
