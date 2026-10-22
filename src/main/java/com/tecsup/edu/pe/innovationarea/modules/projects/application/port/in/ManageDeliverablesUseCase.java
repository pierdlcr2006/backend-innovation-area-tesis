package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.EvaluateDeliverableCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.DeliverableEvaluationPage;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.DeliverableView;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.DeliverableEvaluation;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectRubric;
import java.util.List;
import java.util.UUID;

public interface ManageDeliverablesUseCase {
    List<DeliverableView> list(UUID projectId);
    DeliverableView submit(UUID projectId, UUID deliverableId, UUID documentId, UUID actorId);
    ProjectRubric rubric(UUID rubricId);
    DeliverableEvaluation evaluate(EvaluateDeliverableCommand command);
    DeliverableEvaluationPage myEvaluations(UUID mentorId, UUID projectId, int page, int size);
}
