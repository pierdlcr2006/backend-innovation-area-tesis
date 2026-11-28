package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.DeliverableAiReview;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.DeliverableDocumentUseCase.File;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectRubric;

public interface DeliverableReviewPort {
    DeliverableAiReview review(File file, String stageName, ProjectRubric rubric);
}
