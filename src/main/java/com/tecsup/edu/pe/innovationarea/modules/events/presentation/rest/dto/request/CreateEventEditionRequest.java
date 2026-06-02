package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateEventEditionRequest(
        @NotBlank @Size(max = 180) String name,
        @Min(2020) @Max(2100) int year,
        @NotBlank @Size(max = 30) String period,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @Size(max = 30) String status
) {
}
