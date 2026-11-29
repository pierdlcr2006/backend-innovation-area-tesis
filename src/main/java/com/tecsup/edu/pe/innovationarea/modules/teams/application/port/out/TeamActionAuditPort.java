package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import java.time.Instant;
import java.util.UUID;

public interface TeamActionAuditPort {

    void record(UUID actorId, String method, String path, int responseStatus, long durationMs, Instant occurredAt);
}
