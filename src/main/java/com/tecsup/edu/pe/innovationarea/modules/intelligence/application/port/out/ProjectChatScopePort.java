package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.UUID;

public interface ProjectChatScopePort {

    boolean existsActiveProject(UUID projectId);
}
