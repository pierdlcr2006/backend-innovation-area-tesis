package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMessage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectMessageRepositoryPort {
    ProjectMessage save(ProjectMessage message);
    List<ProjectMessage> list(UUID projectId, UUID afterId, int limit);
    Optional<ProjectMessage> findById(UUID projectId, UUID messageId);
}
