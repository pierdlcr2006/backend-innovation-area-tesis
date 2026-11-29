package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.UUID;
import java.util.Optional;

public interface ApplicationChatScopePort {

    boolean existsApplication(UUID applicationId);

    Optional<ApplicationChatContext> findContextByApplicationId(UUID applicationId);
}
