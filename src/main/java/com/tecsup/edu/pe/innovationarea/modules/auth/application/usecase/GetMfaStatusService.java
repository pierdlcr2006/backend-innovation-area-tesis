package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.config.AuthApplicationProperties;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.MfaStatusResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.GetMfaStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSettingsRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.MfaSettings;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetMfaStatusService implements GetMfaStatusUseCase {

    private final UserRepositoryPort userRepository;
    private final MfaSettingsRepositoryPort mfaSettingsRepository;
    private final AuthApplicationProperties authProperties;

    public GetMfaStatusService(
            UserRepositoryPort userRepository,
            MfaSettingsRepositoryPort mfaSettingsRepository,
            AuthApplicationProperties authProperties
    ) {
        this.userRepository = userRepository;
        this.mfaSettingsRepository = mfaSettingsRepository;
        this.authProperties = authProperties;
    }

    @Override
    @Transactional(readOnly = true)
    public MfaStatusResult getStatus(UUID actorId) {
        var user = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("AUTH_USER_NOT_FOUND", "User was not found"));
        var settings = mfaSettingsRepository.findByUserId(actorId);
        boolean required = authProperties.mfa().enabled()
                && user.passwordHash() != null
                && user.roleCodes().stream().anyMatch(authProperties.mfa().requiredRoles()::contains);

        return settings
                .map(value -> new MfaStatusResult(value.verified(), value.method().name(), value.verifiedAt(), required))
                .orElseGet(() -> new MfaStatusResult(false, null, null, required));
    }
}
