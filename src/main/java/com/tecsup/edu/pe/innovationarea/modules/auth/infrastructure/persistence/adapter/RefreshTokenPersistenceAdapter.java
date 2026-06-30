package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.RefreshToken;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.mapper.RefreshTokenPersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository.SpringDataRefreshTokenRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
public class RefreshTokenPersistenceAdapter implements RefreshTokenRepositoryPort {

    private final SpringDataRefreshTokenRepository refreshTokenRepository;

    public RefreshTokenPersistenceAdapter(SpringDataRefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        return RefreshTokenPersistenceMapper.toDomain(refreshTokenRepository.save(RefreshTokenPersistenceMapper.toEntity(refreshToken)));
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return refreshTokenRepository.findByTokenHash(tokenHash).map(RefreshTokenPersistenceMapper::toDomain);
    }

    @Override
    public void revokeBySessionId(String sessionId) {
        refreshTokenRepository.revokeBySessionId(sessionId, Instant.now());
    }

    @Override
    public void revokeAllByUserId(UUID userId) {
        refreshTokenRepository.revokeAllByUserId(userId, Instant.now());
    }

    @Override
    public Set<String> findActiveSessionIdsByUserId(UUID userId) {
        return refreshTokenRepository.findActiveSessionIdsByUserId(userId, Instant.now());
    }
}
