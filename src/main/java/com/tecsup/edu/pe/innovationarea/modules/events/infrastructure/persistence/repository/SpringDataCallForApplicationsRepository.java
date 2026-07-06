package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.entity.CallForApplicationsJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataCallForApplicationsRepository extends JpaRepository<CallForApplicationsJpaEntity, UUID> {

    List<CallForApplicationsJpaEntity> findAllByEditionIdOrderByStartDateDesc(UUID editionId);

    boolean existsByEditionIdAndStatus(UUID editionId, String status);
}
