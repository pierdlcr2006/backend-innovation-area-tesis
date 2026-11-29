package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.notification;

import java.util.UUID;

public record TeamInvitationNotificationEvent(UUID teamId, String teamName, UUID invitationId, UUID invitedUserId, boolean sendEmail) {
    public TeamInvitationNotificationEvent(UUID teamId, String teamName, UUID invitationId, UUID invitedUserId) {
        this(teamId, teamName, invitationId, invitedUserId, false);
    }
}
