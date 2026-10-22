package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectDeliverable;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectRubric;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Schema(description = "Evaluación del entregable. El servidor calcula la nota ponderada; se deben incluir todos los criterios de la rúbrica.")
public record EvaluateDeliverableRequest(@NotNull UUID rubricId,
                                         @NotNull ProjectDeliverable.Status decision,
                                         @NotBlank @Size(max = 2000) String generalComment,
                                         @NotEmpty List<@Valid CriterionScoreRequest> criteria) {
    public record CriterionScoreRequest(@NotNull UUID criterionId,
                                        @NotNull @DecimalMin("0.00") @Digits(integer = 3, fraction = 2) BigDecimal score,
                                        @Size(max = 1000) String comment) {
        public ProjectRubric.Score toDomain() {
            return new ProjectRubric.Score(criterionId, score, comment);
        }
    }
}
