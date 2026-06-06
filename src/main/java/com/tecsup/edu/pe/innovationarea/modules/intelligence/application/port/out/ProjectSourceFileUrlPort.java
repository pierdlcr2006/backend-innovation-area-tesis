package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.Optional;
import java.util.UUID;

public interface ProjectSourceFileUrlPort {

    Optional<ProjectSourceFileUrl> resolve(UUID projectId, UUID documentId, String fileUrl);
}
