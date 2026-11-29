package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.RefreshTokenJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Set;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataRefreshTokenRepository extends JpaRepository<RefreshTokenJpaEntity, UUID> {

    Optional<RefreshTokenJpaEntity> findByTokenHash(String tokenHash);

    @Modifying
    @Query("update RefreshTokenJpaEntity token set token.revokedAt = :revokedAt where token.sessionId = :sessionId and token.revokedAt is null")
    void revokeBySessionId(@Param("sessionId") String sessionId, @Param("revokedAt") Instant revokedAt);

    @Modifying
    @Query("update RefreshTokenJpaEntity token set token.revokedAt = :revokedAt where token.userId = :userId and token.revokedAt is null")
    void revokeAllByUserId(@Param("userId") UUID userId, @Param("revokedAt") Instant revokedAt);

    @Query("select distinct token.sessionId from RefreshTokenJpaEntity token where token.userId = :userId and token.revokedAt is null and token.expiresAt > :now")
    Set<String> findActiveSessionIdsByUserId(@Param("userId") UUID userId, @Param("now") Instant now);
}
