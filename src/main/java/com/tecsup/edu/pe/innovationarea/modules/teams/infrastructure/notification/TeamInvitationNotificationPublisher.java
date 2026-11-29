package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.notification;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamInvitationNotificationPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TeamInvitationNotificationPublisher implements TeamInvitationNotificationPort {

    private final ApplicationEventPublisher events;

    public TeamInvitationNotificationPublisher(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Override
    public void notifyInvitation(UUID teamId, String teamName, UUID invitationId, UUID invitedUserId, boolean sendEmail) {
        events.publishEvent(new TeamInvitationNotificationEvent(teamId, teamName, invitationId, invitedUserId, sendEmail));
    }
}
