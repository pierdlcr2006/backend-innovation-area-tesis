package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import java.util.UUID;

public interface ProjectLookupPort {
    boolean existsActiveById(UUID projectId);
}
