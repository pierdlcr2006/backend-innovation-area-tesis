package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateChallengeRequest(
        @NotBlank @Size(max = 180) String title,
        @Size(max = 1200) String description,
        @NotBlank String problemStatement,
        String expectedOutcome,
        @Size(max = 180) String sponsor,
        @Size(max = 80) String innovationLineCode,
        @Size(max = 30) String status
) {
}
