package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.MfaSettings;

import java.util.Optional;
import java.util.UUID;

public interface MfaSettingsRepositoryPort {

    Optional<MfaSettings> findByUserId(UUID userId);

    MfaSettings save(MfaSettings settings);
}
