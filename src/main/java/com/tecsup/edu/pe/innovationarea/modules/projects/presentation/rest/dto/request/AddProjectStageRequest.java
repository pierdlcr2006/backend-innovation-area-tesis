package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AddProjectStageRequest(
        @NotBlank @Size(max = 160) String name,
        @Size(max = 1000) String description,
        LocalDate startDate,
        LocalDate endDate,
        @Min(0) int orderIndex
) {
}
