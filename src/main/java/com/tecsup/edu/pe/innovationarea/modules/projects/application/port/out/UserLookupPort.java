package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.util.UUID;

public interface UserLookupPort {

    boolean existsActiveById(UUID userId);

    boolean isActiveTeacher(UUID userId);
}
