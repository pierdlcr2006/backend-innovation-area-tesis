package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.repository;

import com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.entity.ProjectApplicationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface SpringDataProjectApplicationRepository extends JpaRepository<ProjectApplicationJpaEntity, UUID> {

    List<ProjectApplicationJpaEntity> findAllByApplicantUserIdOrderByCreatedAtDesc(UUID applicantUserId);

    boolean existsByApplicantUserIdAndEventEditionIdAndStatusIn(UUID applicantUserId, UUID eventEditionId, Collection<String> statuses);
}
