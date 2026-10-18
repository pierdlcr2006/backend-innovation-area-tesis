package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.notification;

import java.util.UUID;

public record TeamInvitationNotificationEvent(UUID teamId, UUID invitationId, UUID invitedUserId) {
}
