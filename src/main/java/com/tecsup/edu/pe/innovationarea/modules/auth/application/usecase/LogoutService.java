package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.LogoutCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.LogoutUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.SessionStorePort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenHashingPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LogoutService implements LogoutUseCase {

    private final RefreshTokenRepositoryPort refreshTokenRepository;
    private final SessionStorePort sessionStore;
    private final TokenHashingPort tokenHashing;

    public LogoutService(RefreshTokenRepositoryPort refreshTokenRepository, SessionStorePort sessionStore, TokenHashingPort tokenHashing) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.sessionStore = sessionStore;
        this.tokenHashing = tokenHashing;
    }

    @Override
    @Transactional
    public void logout(LogoutCommand command) {
        if (command.refreshToken() != null && !command.refreshToken().isBlank()) {
            refreshTokenRepository.findByTokenHash(tokenHashing.hash(command.refreshToken()))
                    .ifPresent(token -> refreshTokenRepository.save(token.revoke(java.time.Instant.now())));
        }
        refreshTokenRepository.revokeBySessionId(command.sessionId());
        sessionStore.revoke(command.sessionId());
    }
}
