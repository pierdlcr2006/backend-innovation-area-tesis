package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import java.util.UUID;

public interface TeamEventPublisherPort {
    void publishTeamChanged(UUID teamId, String eventType);
    void invitationResponded(UUID teamId, UUID recipientId, String teamName, boolean accepted);
}
