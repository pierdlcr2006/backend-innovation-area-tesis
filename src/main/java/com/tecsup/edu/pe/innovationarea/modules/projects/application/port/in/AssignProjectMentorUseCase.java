package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort.MentorCandidate;
import java.util.List;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AssignProjectMentorCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorAssignment;

public interface AssignProjectMentorUseCase {

    List<MentorCandidate> searchCandidates(java.util.UUID projectId, String search);

    MentorAssignment assignMentor(AssignProjectMentorCommand command);
}
