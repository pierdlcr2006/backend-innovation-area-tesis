package com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command;

import java.util.List;
import java.util.UUID;

public record BulkInviteTeamMembersCommand(
        UUID teamId,
        List<BulkInviteTeamMemberItemCommand> members,
        String message,
        int expiresInDays,
        UUID actorId,
        boolean sendEmail
) {
}
