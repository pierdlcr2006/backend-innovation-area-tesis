package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.notification;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamInvitationNotificationPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class NoOpTeamInvitationNotificationAdapter implements TeamInvitationNotificationPort {

    @Override
    public void notifyInvitation(UUID teamId, UUID invitationId, UUID invitedUserId) {
        // Reserved for email/in-app notifications without coupling the use case to infrastructure.
    }
}
