package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddStageFeedbackCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectCommentResult;

public interface AddStageFeedbackUseCase {
    ProjectCommentResult add(AddStageFeedbackCommand command);
}
