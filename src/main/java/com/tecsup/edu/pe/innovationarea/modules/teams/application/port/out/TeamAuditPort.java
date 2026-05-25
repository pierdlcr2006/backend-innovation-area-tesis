package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import java.util.UUID;

public interface TeamAuditPort {
    void recordTeamCreated(UUID teamId, UUID actorId);
    void recordTeamUpdated(UUID teamId, UUID actorId);
    void recordTeamDeleted(UUID teamId, UUID actorId);
}
