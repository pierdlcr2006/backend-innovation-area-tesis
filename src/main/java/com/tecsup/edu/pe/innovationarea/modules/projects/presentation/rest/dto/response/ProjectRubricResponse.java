package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectRubric;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Schema(description = "Rúbrica vigente y criterios necesarios para evaluar un entregable")
public record ProjectRubricResponse(UUID id, String name, String description, List<CriterionResponse> criteria) {
    public record CriterionResponse(UUID id, String name, String description, int weightPercent,
                                    BigDecimal maxScore, int orderIndex) {
    }

    public static ProjectRubricResponse from(ProjectRubric rubric) {
        return new ProjectRubricResponse(rubric.id(), rubric.name(), rubric.description(), rubric.criteria().stream()
                .map(item -> new CriterionResponse(item.id(), item.name(), item.description(),
                        item.weightPercent(), item.maxScore(), item.orderIndex())).toList());
    }
}
