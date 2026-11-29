package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.entity.UserManagementRoleJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataUserManagementRoleRepository extends JpaRepository<UserManagementRoleJpaEntity, UUID> {

    @EntityGraph(attributePaths = "permissions")
    Optional<UserManagementRoleJpaEntity> findByCode(String code);

    boolean existsByCode(String code);
}
