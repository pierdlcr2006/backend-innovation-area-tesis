package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.ProjectJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataProjectRepository extends JpaRepository<ProjectJpaEntity, UUID>, JpaSpecificationExecutor<ProjectJpaEntity> {

    @EntityGraph(attributePaths = {"innovationLine", "members", "stages", "documents", "evaluations", "comments", "timelineEvents", "kpis"})
    Optional<ProjectJpaEntity> findDetailedById(UUID id);
}
