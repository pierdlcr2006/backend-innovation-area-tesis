package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.entity.ChallengeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataChallengeRepository extends JpaRepository<ChallengeJpaEntity, UUID> {

    List<ChallengeJpaEntity> findAllByEditionIdOrderByCreatedAtDesc(UUID editionId);
}
