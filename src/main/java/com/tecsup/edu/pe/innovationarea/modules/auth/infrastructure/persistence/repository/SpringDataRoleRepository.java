package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.RoleJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface SpringDataRoleRepository extends JpaRepository<RoleJpaEntity, UUID> {

    Optional<RoleJpaEntity> findByCode(String code);

    boolean existsByCode(String code);

    List<RoleJpaEntity> findByActiveTrue();

    @Query(value = """
            SELECT COUNT(*) > 0
              FROM auth.users u
              JOIN auth.user_roles ur ON ur.user_id = u.id
              JOIN auth.roles r ON r.id = ur.role_id
             WHERE u.status = 'ACTIVE'
               AND r.code = :roleCode
               AND r.active = TRUE
               AND (
                   SELECT COUNT(*)
                     FROM auth.user_roles ur2
                     JOIN auth.roles r2 ON r2.id = ur2.role_id
                    WHERE ur2.user_id = u.id
                      AND r2.active = TRUE
               ) = 1
            """, nativeQuery = true)
    boolean existsActiveUserDependingOnlyOnRole(@Param("roleCode") String roleCode);

    @Query(value = """
            SELECT DISTINCT u.id
              FROM auth.users u
              JOIN auth.user_roles ur ON ur.user_id = u.id
              JOIN auth.roles r ON r.id = ur.role_id
             WHERE u.status = 'ACTIVE'
               AND r.code = :roleCode
            """, nativeQuery = true)
    Set<UUID> findActiveUserIdsByRole(@Param("roleCode") String roleCode);
}
