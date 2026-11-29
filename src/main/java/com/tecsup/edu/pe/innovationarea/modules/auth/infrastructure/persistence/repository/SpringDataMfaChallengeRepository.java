package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.MfaChallengeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataMfaChallengeRepository extends JpaRepository<MfaChallengeJpaEntity, UUID> {
}
