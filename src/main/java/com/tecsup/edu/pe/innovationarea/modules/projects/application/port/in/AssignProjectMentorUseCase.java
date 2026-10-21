package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AssignProjectMentorCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorAssignment;

public interface AssignProjectMentorUseCase {

    MentorAssignment assignMentor(AssignProjectMentorCommand command);
}
