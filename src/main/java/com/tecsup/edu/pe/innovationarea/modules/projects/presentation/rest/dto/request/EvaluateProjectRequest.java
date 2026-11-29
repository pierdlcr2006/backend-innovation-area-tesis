package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record EvaluateProjectRequest(
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal score,
        @Size(max = 2000) String comments
) {
}
