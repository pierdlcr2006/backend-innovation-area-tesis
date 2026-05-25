package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.PermissionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataPermissionRepository extends JpaRepository<PermissionJpaEntity, UUID> {

    Optional<PermissionJpaEntity> findByCode(String code);

    List<PermissionJpaEntity> findByActiveTrueAndCodeIn(Collection<String> codes);
}
