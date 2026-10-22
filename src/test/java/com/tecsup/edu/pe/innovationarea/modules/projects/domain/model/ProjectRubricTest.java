package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProjectRubricTest {
    private final UUID first = UUID.randomUUID();
    private final UUID second = UUID.randomUUID();
    private final ProjectRubric rubric = new ProjectRubric(UUID.randomUUID(), "General", "Descripción", List.of(
            new ProjectRubric.Criterion(first, "Calidad", null, 40, BigDecimal.TEN, 0),
            new ProjectRubric.Criterion(second, "Claridad", null, 60, BigDecimal.TEN, 1)));

    @Test
    void calculatesWeightedScoreOnTenPointScale() {
        assertThat(rubric.total(List.of(new ProjectRubric.Score(first, new BigDecimal("8"), null),
                new ProjectRubric.Score(second, new BigDecimal("6"), null))))
                .isEqualByComparingTo("6.80");
    }

    @Test
    void rejectsMissingDuplicateAndOutOfRangeCriteria() {
        assertThatThrownBy(() -> rubric.total(List.of(new ProjectRubric.Score(first, BigDecimal.TEN, null))))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> rubric.total(List.of(new ProjectRubric.Score(first, BigDecimal.TEN, null),
                new ProjectRubric.Score(first, BigDecimal.TEN, null))))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> rubric.total(List.of(new ProjectRubric.Score(first, new BigDecimal("11"), null),
                new ProjectRubric.Score(second, BigDecimal.TEN, null))))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> rubric.total(List.of(new ProjectRubric.Score(first, new BigDecimal("8.123"), null),
                new ProjectRubric.Score(second, BigDecimal.TEN, null))))
                .isInstanceOf(BusinessException.class);
    }
}
