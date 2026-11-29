package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import java.util.UUID;

public interface UserLookupPort {
    boolean existsActiveById(UUID userId);
}
