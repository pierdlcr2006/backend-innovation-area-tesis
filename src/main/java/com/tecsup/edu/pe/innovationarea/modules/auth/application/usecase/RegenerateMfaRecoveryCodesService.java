package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.RegenerateMfaRecoveryCodesCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.MfaRecoveryCodesResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.RegenerateMfaRecoveryCodesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaRecoveryCodeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSecretGeneratorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSecretProtectorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSettingsRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaTotpPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenHashingPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.MfaRecoveryCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class RegenerateMfaRecoveryCodesService implements RegenerateMfaRecoveryCodesUseCase {

    private static final int RECOVERY_CODE_COUNT = 10;

    private final MfaSettingsRepositoryPort mfaSettingsRepository;
    private final MfaRecoveryCodeRepositoryPort recoveryCodeRepository;
    private final MfaSecretGeneratorPort secretGenerator;
    private final MfaSecretProtectorPort secretProtector;
    private final MfaTotpPort totp;
    private final TokenHashingPort tokenHashing;
    private final Clock clock;

    public RegenerateMfaRecoveryCodesService(
            MfaSettingsRepositoryPort mfaSettingsRepository,
            MfaRecoveryCodeRepositoryPort recoveryCodeRepository,
            MfaSecretGeneratorPort secretGenerator,
            MfaSecretProtectorPort secretProtector,
            MfaTotpPort totp,
            TokenHashingPort tokenHashing,
            Clock clock
    ) {
        this.mfaSettingsRepository = mfaSettingsRepository;
        this.recoveryCodeRepository = recoveryCodeRepository;
        this.secretGenerator = secretGenerator;
        this.secretProtector = secretProtector;
        this.totp = totp;
        this.tokenHashing = tokenHashing;
        this.clock = clock;
    }

    @Override
    @Transactional
    public MfaRecoveryCodesResult regenerate(RegenerateMfaRecoveryCodesCommand command) {
        var settings = mfaSettingsRepository.findByUserId(command.actorId())
                .orElseThrow(() -> new BusinessException("AUTH_MFA_NOT_ENABLED", "MFA is not enabled"));
        if (!settings.verified() || !totp.verify(secretProtector.reveal(settings.encryptedSecret()), command.code())) {
            throw new BusinessException("AUTH_MFA_INVALID_CODE", "Invalid MFA code");
        }

        var now = clock.instant();
        var rawCodes = secretGenerator.generateRecoveryCodes(RECOVERY_CODE_COUNT);
        UserId userId = new UserId(command.actorId());
        recoveryCodeRepository.replaceByUserId(command.actorId(), rawCodes.stream()
                .map(code -> MfaRecoveryCode.create(userId, tokenHashing.hash(VerifyMfaSetupService.normalizeRecoveryCode(code)), now))
                .toList());
        return new MfaRecoveryCodesResult(rawCodes);
    }
}
