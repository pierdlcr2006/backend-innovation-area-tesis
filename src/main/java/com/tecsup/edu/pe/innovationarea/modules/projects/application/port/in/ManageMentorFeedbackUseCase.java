package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectCommentResult;
import java.util.UUID;

public interface ManageMentorFeedbackUseCase {
    ProjectCommentResult edit(UUID projectId, UUID feedbackId, UUID actorId, String content);
    void delete(UUID projectId, UUID feedbackId, UUID actorId);
}
