package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.auth;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.SessionStorePort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserSessionRevocationPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuthUserSessionRevocationAdapter implements UserSessionRevocationPort {

    private final RefreshTokenRepositoryPort refreshTokenRepository;
    private final SessionStorePort sessionStore;

    public AuthUserSessionRevocationAdapter(RefreshTokenRepositoryPort refreshTokenRepository, SessionStorePort sessionStore) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.sessionStore = sessionStore;
    }

    @Override
    public void revokeActiveSessions(UUID userId) {
        var activeSessionIds = refreshTokenRepository.findActiveSessionIdsByUserId(userId);
        refreshTokenRepository.revokeAllByUserId(userId);
        activeSessionIds.forEach(sessionStore::revoke);
    }
}
