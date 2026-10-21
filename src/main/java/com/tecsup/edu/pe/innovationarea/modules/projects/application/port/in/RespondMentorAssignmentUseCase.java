package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorAssignment;
import java.util.List;
import java.util.UUID;

public interface RespondMentorAssignmentUseCase {
    List<MentorAssignment> listMine(UUID mentorId);
    MentorAssignment respond(UUID projectId, UUID mentorId, boolean accept);
}
