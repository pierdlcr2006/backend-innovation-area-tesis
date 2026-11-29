package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.event;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamEventPublisherPort;
import org.springframework.stereotype.Component;
import org.springframework.context.ApplicationEventPublisher;

import java.util.UUID;

@Component
public class TeamEventPublisher implements TeamEventPublisherPort {
    private final ApplicationEventPublisher events;

    public TeamEventPublisher(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Override
    public void invitationResponded(UUID teamId, UUID recipientId, String teamName, boolean accepted) {
        events.publishEvent(new TeamInvitationRespondedNotificationEvent(teamId, recipientId, teamName, accepted));
    }

    @Override
    public void publishTeamChanged(UUID teamId, String eventType) {
    }
}
