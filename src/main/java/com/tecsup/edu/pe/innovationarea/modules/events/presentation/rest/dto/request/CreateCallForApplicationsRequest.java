package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateCallForApplicationsRequest(
        @NotBlank @Size(max = 180) String title,
        @Size(max = 1200) String description,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @Schema(
                description = "Initial call lifecycle status. Only DRAFT is allowed on creation; use PATCH /status for transitions.",
                example = "DRAFT",
                allowableValues = {"DRAFT"}
        )
        @Size(max = 30) String status,
        String rules,
        String requirements,
        @Min(1) Integer maxTeamSize
) {
}
