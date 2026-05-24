package com.tecsup.edu.pe.innovationarea.modules.projects.domain.service;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.math.BigDecimal;

public class ProjectEvaluationPolicy {

    public void ensureValidScore(BigDecimal score) {
        if (score == null || score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BusinessException("PROJECT_INVALID_EVALUATION_SCORE", "Evaluation score must be between 0 and 100");
        }
    }
}
