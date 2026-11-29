package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.entity.InnovationEventJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataInnovationEventRepository extends JpaRepository<InnovationEventJpaEntity, UUID> {

    Optional<InnovationEventJpaEntity> findByType(String type);

    List<InnovationEventJpaEntity> findAllByOrderByNameAsc();
}
