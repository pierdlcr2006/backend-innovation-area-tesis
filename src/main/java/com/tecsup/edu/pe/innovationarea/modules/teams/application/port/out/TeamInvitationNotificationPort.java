package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import java.util.UUID;

public interface TeamInvitationNotificationPort {
    default void notifyInvitation(UUID teamId, String teamName, UUID invitationId, UUID invitedUserId) {
        notifyInvitation(teamId, teamName, invitationId, invitedUserId, false);
    }

    void notifyInvitation(UUID teamId, String teamName, UUID invitationId, UUID invitedUserId, boolean sendEmail);
}
