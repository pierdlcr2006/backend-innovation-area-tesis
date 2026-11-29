package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ProjectApplicationRepositoryPort {

    Optional<ProjectApplication> findById(UUID id);

    List<ProjectApplication> findByApplicantUserId(UUID applicantUserId);

    boolean existsByApplicantUserIdAndEventEditionIdAndStatuses(UUID applicantUserId, UUID eventEditionId, Set<String> statuses);

    Optional<List<UUID>> lockAvailableTeamMembers(UUID teamId, UUID ownerId);

    void linkTeam(UUID applicationId, UUID teamId, java.time.Instant now);

    ProjectApplication save(ProjectApplication application);
}
