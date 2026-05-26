package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.InnovationLineJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataInnovationLineRepository extends JpaRepository<InnovationLineJpaEntity, UUID> {

    Optional<InnovationLineJpaEntity> findByCodeAndActiveTrue(String code);

    Optional<InnovationLineJpaEntity> findByCode(String code);

    List<InnovationLineJpaEntity> findAllByActiveTrueOrderByNameAsc();
}
