package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.DeliverableEvaluation;
import java.util.List;

public record DeliverableEvaluationPage(List<DeliverableEvaluation> content, int page, int size,
                                        long totalElements, int totalPages) {
}
