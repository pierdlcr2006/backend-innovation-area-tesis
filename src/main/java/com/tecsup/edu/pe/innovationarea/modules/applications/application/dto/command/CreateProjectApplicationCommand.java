package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command;

import java.io.InputStream;
import java.util.List;
import java.util.UUID;

public record CreateProjectApplicationCommand(
        String title,
        String problem,
        String solution,
        String expectedImpact,
        String originType,
        UUID eventEditionId,
        UUID callId,
        UUID challengeId,
        String innovationLineCode,
        String campusCode,
        String careerCode,
        UUID teacherReferrerUserId,
        List<ApplicationMemberCommand> members,
        String fileName,
        String contentType,
        long fileSize,
        InputStream content,
        UUID actorId,
        UUID teamId
) {
}
