package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.RefreshToken;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface RefreshTokenRepositoryPort {

    RefreshToken save(RefreshToken refreshToken);

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    void revokeBySessionId(String sessionId);

    void revokeAllByUserId(UUID userId);

    Set<String> findActiveSessionIdsByUserId(UUID userId);
}
