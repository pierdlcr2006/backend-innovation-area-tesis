package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.mapper;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.RefreshToken;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.RefreshTokenJpaEntity;

public final class RefreshTokenPersistenceMapper {

    private RefreshTokenPersistenceMapper() {
    }

    public static RefreshToken toDomain(RefreshTokenJpaEntity entity) {
        return new RefreshToken(
                entity.getId(),
                new UserId(entity.getUserId()),
                entity.getSessionId(),
                entity.getTokenHash(),
                entity.getExpiresAt(),
                entity.getRevokedAt(),
                entity.getCreatedAt(),
                entity.getCreatedByIp(),
                entity.getUserAgent()
        );
    }

    public static RefreshTokenJpaEntity toEntity(RefreshToken domain) {
        RefreshTokenJpaEntity entity = new RefreshTokenJpaEntity();
        entity.setId(domain.id());
        entity.setUserId(domain.userId().value());
        entity.setSessionId(domain.sessionId());
        entity.setTokenHash(domain.tokenHash());
        entity.setExpiresAt(domain.expiresAt());
        entity.setRevokedAt(domain.revokedAt());
        entity.setCreatedAt(domain.createdAt());
        entity.setCreatedByIp(domain.createdByIp());
        entity.setUserAgent(domain.userAgent());
        return entity;
    }
}
