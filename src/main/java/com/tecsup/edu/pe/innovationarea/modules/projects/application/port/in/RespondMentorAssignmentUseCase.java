package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorAssignment;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorAssignmentProjectResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import java.util.List;
import java.util.UUID;

public interface RespondMentorAssignmentUseCase {
    List<MentorAssignment> listMine(UUID mentorId);
    PagedResult<MentorAssignment> pageMine(UUID mentorId, String query, MentorAssignment.Status status, UUID assignmentId, int page, int size);
    MentorAssignmentProjectResult projectDetail(UUID mentorId, UUID assignmentId);
    MentorAssignment respond(UUID projectId, UUID mentorId, boolean accept);
}
