package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface ApplicationProjectConversionPort {
    boolean lockApplication(UUID applicationId);

    Optional<UUID> findProjectId(UUID applicationId);

    void link(UUID applicationId, UUID projectId, UUID actorId, Instant convertedAt);
}
