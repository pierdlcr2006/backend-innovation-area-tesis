package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import java.util.UUID;

public interface ApplicationUserLookupPort {

    boolean existsActiveById(UUID userId);

    boolean existsActiveTeacherById(UUID userId);
}
