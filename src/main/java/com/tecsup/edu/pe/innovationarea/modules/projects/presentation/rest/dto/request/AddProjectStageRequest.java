package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AddProjectStageRequest(
        @Schema(description = "Nombre del hito.", example = "Prototipo funcional")
        @NotBlank @Size(max = 160) String name,
        @Size(max = 1000) String description,
        LocalDate startDate,
        LocalDate endDate,
        @Schema(description = "Posición única del hito en el cronograma, empezando en cero.", example = "0")
        @Min(0) int orderIndex
) {
}
