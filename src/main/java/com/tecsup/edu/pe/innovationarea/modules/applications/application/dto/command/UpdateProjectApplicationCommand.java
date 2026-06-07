package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command;

import java.util.List;
import java.util.UUID;

public record UpdateProjectApplicationCommand(
        UUID applicationId,
        String title,
        String problem,
        String solution,
        String expectedImpact,
        String campusCode,
        String careerCode,
        List<ApplicationMemberCommand> members,
        UUID actorId
) {
}
