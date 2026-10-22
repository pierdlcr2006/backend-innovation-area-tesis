package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectRubric;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRubricRepositoryPort {
    Optional<ProjectRubric> findById(UUID id);
}
