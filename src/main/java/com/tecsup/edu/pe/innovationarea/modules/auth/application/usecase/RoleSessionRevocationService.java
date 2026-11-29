package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RoleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.SessionStorePort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;
import org.springframework.stereotype.Service;

@Service
class RoleSessionRevocationService {

    private final RoleRepositoryPort roleRepository;
    private final RefreshTokenRepositoryPort refreshTokenRepository;
    private final SessionStorePort sessionStore;

    RoleSessionRevocationService(RoleRepositoryPort roleRepository, RefreshTokenRepositoryPort refreshTokenRepository, SessionStorePort sessionStore) {
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.sessionStore = sessionStore;
    }

    void revokeActiveSessionsByRole(RoleCode roleCode) {
        roleRepository.findActiveUserIdsByRole(roleCode).forEach(userId -> {
            var activeSessionIds = refreshTokenRepository.findActiveSessionIdsByUserId(userId);
            refreshTokenRepository.revokeAllByUserId(userId);
            activeSessionIds.forEach(sessionStore::revoke);
        });
    }
}
