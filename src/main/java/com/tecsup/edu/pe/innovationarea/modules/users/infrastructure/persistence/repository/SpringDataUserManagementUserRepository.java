package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.entity.UserManagementUserJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataUserManagementUserRepository extends JpaRepository<UserManagementUserJpaEntity, UUID>, JpaSpecificationExecutor<UserManagementUserJpaEntity> {

    @EntityGraph(attributePaths = {"roles", "roles.permissions"})
    Optional<UserManagementUserJpaEntity> findWithRolesById(UUID id);

    @EntityGraph(attributePaths = {"roles", "roles.permissions"})
    Optional<UserManagementUserJpaEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByDni(String dni);
}
