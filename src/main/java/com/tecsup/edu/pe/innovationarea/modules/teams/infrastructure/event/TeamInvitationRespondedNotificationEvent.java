package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.event;

import java.util.UUID;

public record TeamInvitationRespondedNotificationEvent(UUID teamId, UUID recipientId, String teamName, boolean accepted) { }
