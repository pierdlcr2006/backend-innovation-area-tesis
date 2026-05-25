package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CreateTeamRequest(
        @NotBlank
        @Size(max = 180)
        String name,

        @Size(max = 1200)
        String description,

        @NotBlank
        @Size(max = 40)
        String campusCode,

        Set<@Size(max = 50) String> tags
) {
}
