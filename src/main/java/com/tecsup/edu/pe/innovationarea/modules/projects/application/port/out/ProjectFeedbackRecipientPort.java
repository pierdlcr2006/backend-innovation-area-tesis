package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.util.Set;
import java.util.UUID;

public interface ProjectFeedbackRecipientPort {

    Set<UUID> activeLinkedTeamMemberIds(UUID projectId);
}
