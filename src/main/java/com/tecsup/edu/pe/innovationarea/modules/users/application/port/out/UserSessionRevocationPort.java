package com.tecsup.edu.pe.innovationarea.modules.users.application.port.out;

import java.util.UUID;

public interface UserSessionRevocationPort {

    void revokeActiveSessions(UUID userId);
}
