package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.DisableMfaCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.DisableMfaUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaRecoveryCodeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSecretProtectorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSettingsRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaTotpPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;

@Service
public class DisableMfaService implements DisableMfaUseCase {

    private final MfaSettingsRepositoryPort mfaSettingsRepository;
    private final MfaRecoveryCodeRepositoryPort recoveryCodeRepository;
    private final MfaSecretProtectorPort secretProtector;
    private final MfaTotpPort totp;
    private final Clock clock;

    public DisableMfaService(
            MfaSettingsRepositoryPort mfaSettingsRepository,
            MfaRecoveryCodeRepositoryPort recoveryCodeRepository,
            MfaSecretProtectorPort secretProtector,
            MfaTotpPort totp,
            Clock clock
    ) {
        this.mfaSettingsRepository = mfaSettingsRepository;
        this.recoveryCodeRepository = recoveryCodeRepository;
        this.secretProtector = secretProtector;
        this.totp = totp;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void disable(DisableMfaCommand command) {
        var settings = mfaSettingsRepository.findByUserId(command.actorId())
                .orElseThrow(() -> new BusinessException("AUTH_MFA_NOT_ENABLED", "MFA is not enabled"));
        if (!settings.verified()) {
            throw new BusinessException("AUTH_MFA_NOT_ENABLED", "MFA is not enabled");
        }
        if (!totp.verify(secretProtector.reveal(settings.encryptedSecret()), command.code())) {
            throw new BusinessException("AUTH_MFA_INVALID_CODE", "Invalid MFA code");
        }
        mfaSettingsRepository.save(settings.disable(clock.instant()));
        recoveryCodeRepository.replaceByUserId(command.actorId(), List.of());
    }
}
