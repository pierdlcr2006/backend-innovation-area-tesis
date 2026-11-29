package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectDeliverable;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectRubric;
import java.util.List;
import java.util.UUID;

public record EvaluateDeliverableCommand(UUID projectId, UUID deliverableId, UUID mentorId,
                                         UUID rubricId, ProjectDeliverable.Status decision,
                                         String generalComment, List<ProjectRubric.Score> scores) {
}
