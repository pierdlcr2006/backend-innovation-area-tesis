package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public record ProjectRubric(UUID id, String name, String description, List<Criterion> criteria) {
    public record Criterion(UUID id, String name, String description, int weightPercent,
                            BigDecimal maxScore, int orderIndex) {
    }

    public record Score(UUID criterionId, BigDecimal score, String comment) {
    }

    public ProjectRubric {
        criteria = List.copyOf(criteria);
    }

    public BigDecimal total(List<Score> scores) {
        if (criteria.isEmpty() || criteria.stream().mapToInt(Criterion::weightPercent).sum() != 100
                || scores == null || scores.size() != criteria.size()) {
            throw new BusinessException("RUBRIC_SCORES_INVALID", "Debe calificar todos los criterios de una rúbrica válida");
        }
        Set<UUID> distinct = scores.stream().map(Score::criterionId).collect(Collectors.toSet());
        if (distinct.size() != criteria.size()) {
            throw new BusinessException("RUBRIC_SCORES_INVALID", "No se pueden repetir criterios en la evaluación");
        }
        Map<UUID, Score> byCriterion = scores.stream().collect(Collectors.toMap(Score::criterionId, score -> score));
        BigDecimal total = BigDecimal.ZERO;
        for (Criterion criterion : criteria) {
            Score score = byCriterion.get(criterion.id());
            if (score == null || score.score() == null || score.score().compareTo(BigDecimal.ZERO) < 0
                    || score.score().compareTo(criterion.maxScore()) > 0
                    || score.score().scale() > 2
                    || (score.comment() != null && score.comment().length() > 1000)) {
                throw new BusinessException("RUBRIC_SCORE_OUT_OF_RANGE",
                        "Cada criterio requiere una nota entre cero y su máximo, con hasta dos decimales, y un comentario de hasta 1000 caracteres");
            }
            total = total.add(score.score().divide(criterion.maxScore(), 6, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(criterion.weightPercent()))
                    .divide(BigDecimal.TEN, 6, RoundingMode.HALF_UP));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
