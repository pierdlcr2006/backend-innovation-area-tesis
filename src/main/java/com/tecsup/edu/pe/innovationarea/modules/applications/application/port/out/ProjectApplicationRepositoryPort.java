package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectApplicationRepositoryPort {

    Optional<ProjectApplication> findById(UUID id);

    List<ProjectApplication> findByApplicantUserId(UUID applicantUserId);

    ProjectApplication save(ProjectApplication application);
}
