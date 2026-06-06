package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.UUID;
import java.util.Optional;

public interface ProjectChatScopePort {

    boolean existsActiveProject(UUID projectId);

    Optional<ProjectChatContext> findContextByProjectId(UUID projectId);
}
