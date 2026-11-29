package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.MfaRecoveryCode;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface MfaRecoveryCodeRepositoryPort {

    List<MfaRecoveryCode> findUnusedByUserId(UUID userId);

    void replaceByUserId(UUID userId, Collection<MfaRecoveryCode> recoveryCodes);

    void markUsed(UUID id, Instant usedAt);
}
