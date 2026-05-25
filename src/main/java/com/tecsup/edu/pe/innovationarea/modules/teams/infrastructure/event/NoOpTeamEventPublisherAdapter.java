package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.event;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamEventPublisherPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class NoOpTeamEventPublisherAdapter implements TeamEventPublisherPort {

    @Override
    public void publishTeamChanged(UUID teamId, String eventType) {
    }
}
