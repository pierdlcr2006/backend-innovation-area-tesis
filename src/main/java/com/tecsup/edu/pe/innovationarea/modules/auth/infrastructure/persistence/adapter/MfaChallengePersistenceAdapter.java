package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaChallengeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.MfaChallenge;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.MfaChallengeJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository.SpringDataMfaChallengeRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class MfaChallengePersistenceAdapter implements MfaChallengeRepositoryPort {

    private final SpringDataMfaChallengeRepository repository;

    public MfaChallengePersistenceAdapter(SpringDataMfaChallengeRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<MfaChallenge> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public MfaChallenge save(MfaChallenge challenge) {
        return toDomain(repository.save(toEntity(challenge)));
    }

    private MfaChallenge toDomain(MfaChallengeJpaEntity entity) {
        return new MfaChallenge(
                entity.getId(),
                new UserId(entity.getUserId()),
                entity.getStatus(),
                entity.getExpiresAt(),
                entity.getAttempts(),
                entity.getCreatedAt(),
                entity.getVerifiedAt()
        );
    }

    private MfaChallengeJpaEntity toEntity(MfaChallenge challenge) {
        MfaChallengeJpaEntity entity = new MfaChallengeJpaEntity();
        entity.setId(challenge.id());
        entity.setUserId(challenge.userId().value());
        entity.setStatus(challenge.status());
        entity.setExpiresAt(challenge.expiresAt());
        entity.setAttempts(challenge.attempts());
        entity.setCreatedAt(challenge.createdAt());
        entity.setVerifiedAt(challenge.verifiedAt());
        return entity;
    }
}
