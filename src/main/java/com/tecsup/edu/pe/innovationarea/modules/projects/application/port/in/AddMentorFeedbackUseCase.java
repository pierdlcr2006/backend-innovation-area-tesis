package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddProjectCommentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectCommentResult;

public interface AddMentorFeedbackUseCase {

    ProjectCommentResult add(AddProjectCommentCommand command);
}
