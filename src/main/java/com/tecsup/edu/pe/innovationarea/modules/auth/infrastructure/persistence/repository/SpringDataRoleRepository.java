package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.RoleJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataRoleRepository extends JpaRepository<RoleJpaEntity, UUID> {

    Optional<RoleJpaEntity> findByCode(String code);

    List<RoleJpaEntity> findByActiveTrue();
}
