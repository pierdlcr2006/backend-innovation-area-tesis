package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.util.List;
import java.util.UUID;

public record AddStageFeedbackCommand(UUID projectId, UUID stageId, UUID actorId,
                                      String content, List<UploadProjectDocumentCommand> files) {
}
