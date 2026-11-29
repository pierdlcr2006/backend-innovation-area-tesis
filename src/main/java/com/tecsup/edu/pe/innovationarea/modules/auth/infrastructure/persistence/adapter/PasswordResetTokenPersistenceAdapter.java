package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.PasswordResetTokenRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.PasswordResetToken;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.PasswordResetTokenJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository.SpringDataPasswordResetTokenRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PasswordResetTokenPersistenceAdapter implements PasswordResetTokenRepositoryPort {

    private final SpringDataPasswordResetTokenRepository repository;

    public PasswordResetTokenPersistenceAdapter(SpringDataPasswordResetTokenRepository repository) {
        this.repository = repository;
    }

    @Override
    public PasswordResetToken save(PasswordResetToken token) {
        return toDomain(repository.save(toEntity(token)));
    }

    @Override
    public Optional<PasswordResetToken> findByTokenHash(String tokenHash) {
        return repository.findByTokenHash(tokenHash).map(this::toDomain);
    }

    private PasswordResetToken toDomain(PasswordResetTokenJpaEntity entity) {
        return new PasswordResetToken(
                entity.getId(),
                new UserId(entity.getUserId()),
                entity.getTokenHash(),
                entity.getExpiresAt(),
                entity.getUsedAt(),
                entity.getRequestedIp(),
                entity.getUserAgent(),
                entity.getCreatedAt()
        );
    }

    private PasswordResetTokenJpaEntity toEntity(PasswordResetToken token) {
        PasswordResetTokenJpaEntity entity = new PasswordResetTokenJpaEntity();
        entity.setId(token.id());
        entity.setUserId(token.userId().value());
        entity.setTokenHash(token.tokenHash());
        entity.setExpiresAt(token.expiresAt());
        entity.setUsedAt(token.usedAt());
        entity.setRequestedIp(token.requestedIp());
        entity.setUserAgent(token.userAgent());
        entity.setCreatedAt(token.createdAt());
        return entity;
    }
}
