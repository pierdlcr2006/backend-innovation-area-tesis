package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.Optional;
import java.util.UUID;

public interface ApplicationSourceFileUrlPort {

    Optional<ApplicationSourceFileUrl> resolve(UUID applicationId, UUID documentId, String fileUrl);
}
