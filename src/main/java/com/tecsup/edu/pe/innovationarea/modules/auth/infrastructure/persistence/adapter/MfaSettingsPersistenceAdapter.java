package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSettingsRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.MfaSettings;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.MfaSettingsJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository.SpringDataMfaSettingsRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class MfaSettingsPersistenceAdapter implements MfaSettingsRepositoryPort {

    private final SpringDataMfaSettingsRepository repository;

    public MfaSettingsPersistenceAdapter(SpringDataMfaSettingsRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<MfaSettings> findByUserId(UUID userId) {
        return repository.findById(userId).map(this::toDomain);
    }

    @Override
    public MfaSettings save(MfaSettings settings) {
        return toDomain(repository.save(toEntity(settings)));
    }

    private MfaSettings toDomain(MfaSettingsJpaEntity entity) {
        return new MfaSettings(
                new UserId(entity.getUserId()),
                entity.isEnabled(),
                entity.getMethod(),
                entity.getEncryptedSecret(),
                entity.getVerifiedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private MfaSettingsJpaEntity toEntity(MfaSettings settings) {
        MfaSettingsJpaEntity entity = new MfaSettingsJpaEntity();
        entity.setUserId(settings.userId().value());
        entity.setEnabled(settings.enabled());
        entity.setMethod(settings.method());
        entity.setEncryptedSecret(settings.encryptedSecret());
        entity.setVerifiedAt(settings.verifiedAt());
        entity.setCreatedAt(settings.createdAt());
        entity.setUpdatedAt(settings.updatedAt());
        return entity;
    }
}
