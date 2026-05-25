package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.audit;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamAuditPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class NoOpTeamAuditAdapter implements TeamAuditPort {

    @Override
    public void recordTeamCreated(UUID teamId, UUID actorId) {
    }

    @Override
    public void recordTeamUpdated(UUID teamId, UUID actorId) {
    }

    @Override
    public void recordTeamDeleted(UUID teamId, UUID actorId) {
    }
}
