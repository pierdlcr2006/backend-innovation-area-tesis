package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaRecoveryCodeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.MfaRecoveryCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.MfaRecoveryCodeJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository.SpringDataMfaRecoveryCodeRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Component
public class MfaRecoveryCodePersistenceAdapter implements MfaRecoveryCodeRepositoryPort {

    private final SpringDataMfaRecoveryCodeRepository repository;

    public MfaRecoveryCodePersistenceAdapter(SpringDataMfaRecoveryCodeRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<MfaRecoveryCode> findUnusedByUserId(UUID userId) {
        return repository.findByUserIdAndUsedAtIsNull(userId).stream().map(this::toDomain).toList();
    }

    @Override
    public void replaceByUserId(UUID userId, Collection<MfaRecoveryCode> recoveryCodes) {
        repository.deleteByUserId(userId);
        repository.saveAll(recoveryCodes.stream().map(this::toEntity).toList());
    }

    @Override
    public void markUsed(UUID id, Instant usedAt) {
        repository.findById(id).ifPresent(entity -> {
            entity.setUsedAt(usedAt);
            repository.save(entity);
        });
    }

    private MfaRecoveryCode toDomain(MfaRecoveryCodeJpaEntity entity) {
        return new MfaRecoveryCode(
                entity.getId(),
                new UserId(entity.getUserId()),
                entity.getCodeHash(),
                entity.getUsedAt(),
                entity.getCreatedAt()
        );
    }

    private MfaRecoveryCodeJpaEntity toEntity(MfaRecoveryCode recoveryCode) {
        MfaRecoveryCodeJpaEntity entity = new MfaRecoveryCodeJpaEntity();
        entity.setId(recoveryCode.id());
        entity.setUserId(recoveryCode.userId().value());
        entity.setCodeHash(recoveryCode.codeHash());
        entity.setUsedAt(recoveryCode.usedAt());
        entity.setCreatedAt(recoveryCode.createdAt());
        return entity;
    }
}
