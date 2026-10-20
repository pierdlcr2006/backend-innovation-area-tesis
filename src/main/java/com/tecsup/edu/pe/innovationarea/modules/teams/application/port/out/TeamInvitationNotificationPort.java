package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import java.util.UUID;

public interface TeamInvitationNotificationPort {
    void notifyInvitation(UUID teamId, String teamName, UUID invitationId, UUID invitedUserId);
}
