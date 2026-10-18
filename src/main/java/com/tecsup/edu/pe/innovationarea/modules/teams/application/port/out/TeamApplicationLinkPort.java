package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface TeamApplicationLinkPort {

    Optional<UUID> findTeamId(UUID applicationId);

    void link(UUID applicationId, UUID teamId, Instant now);
}
