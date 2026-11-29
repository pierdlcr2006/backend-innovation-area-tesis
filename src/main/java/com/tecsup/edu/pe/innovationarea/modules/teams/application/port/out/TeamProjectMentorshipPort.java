package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import java.util.UUID;

/** Coordinates an accepted team mentor invitation with the linked project. */
public interface TeamProjectMentorshipPort {
    void acceptMentor(UUID projectId, UUID mentorId);
}
