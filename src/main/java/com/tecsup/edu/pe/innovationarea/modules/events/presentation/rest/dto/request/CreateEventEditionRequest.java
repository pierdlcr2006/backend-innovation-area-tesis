package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateEventEditionRequest(
        @NotBlank @Size(max = 180) String name,
        @Min(2020) @Max(2100) int year,
        @Schema(
                description = "Institutional period for the event edition.",
                example = "MID_YEAR",
                allowableValues = {"MID_YEAR", "END_YEAR"}
        )
        @NotBlank @Size(max = 30) String period,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @Schema(
                description = "Initial lifecycle status. Only DRAFT is allowed on creation; use PATCH /status for transitions.",
                example = "DRAFT",
                allowableValues = {"DRAFT"}
        )
        @Size(max = 30) String status
) {
}
