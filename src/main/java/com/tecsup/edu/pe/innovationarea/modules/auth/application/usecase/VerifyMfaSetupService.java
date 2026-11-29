package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.VerifyMfaSetupCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.MfaRecoveryCodesResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.VerifyMfaSetupUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaRecoveryCodeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSecretGeneratorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSecretProtectorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSettingsRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaTotpPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenHashingPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.MfaRecoveryCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.MfaSettings;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class VerifyMfaSetupService implements VerifyMfaSetupUseCase {

    private static final int RECOVERY_CODE_COUNT = 10;

    private final MfaSettingsRepositoryPort mfaSettingsRepository;
    private final MfaRecoveryCodeRepositoryPort recoveryCodeRepository;
    private final MfaSecretGeneratorPort secretGenerator;
    private final MfaSecretProtectorPort secretProtector;
    private final MfaTotpPort totp;
    private final TokenHashingPort tokenHashing;
    private final Clock clock;

    public VerifyMfaSetupService(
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
    public MfaRecoveryCodesResult verify(VerifyMfaSetupCommand command) {
        MfaSettings settings = mfaSettingsRepository.findByUserId(command.actorId())
                .orElseThrow(() -> new BusinessException("AUTH_MFA_SETUP_NOT_STARTED", "MFA setup has not been started"));

        String secret = secretProtector.reveal(settings.encryptedSecret());
        if (!totp.verify(secret, command.code())) {
            throw new BusinessException("AUTH_MFA_INVALID_CODE", "Invalid MFA code");
        }

        Instant now = clock.instant();
        mfaSettingsRepository.save(settings.verify(now));
        List<String> rawCodes = secretGenerator.generateRecoveryCodes(RECOVERY_CODE_COUNT);
        UserId userId = new UserId(command.actorId());
        recoveryCodeRepository.replaceByUserId(command.actorId(), rawCodes.stream()
                .map(code -> MfaRecoveryCode.create(userId, tokenHashing.hash(normalizeRecoveryCode(code)), now))
                .toList());

        return new MfaRecoveryCodesResult(rawCodes);
    }

    static String normalizeRecoveryCode(String code) {
        return code == null ? "" : code.replace("-", "").replace(" ", "").trim().toUpperCase();
    }
}
