package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

public record UpdateProjectRequest(
        @NotBlank @Size(max = 180) String name,
        @NotBlank @Size(max = 2000) String description,
        @Size(max = 1200) String executiveSummary,
        @NotBlank @Size(max = 80) String innovationLineCode,
        @Size(max = 30) String visibility,
        @NotBlank @Size(max = 40) String campusCode,
        @NotBlank @Size(max = 40) String careerCode,
        LocalDate startDate,
        LocalDate endDate,
        Set<@Size(max = 40) String> tags
) {
}
