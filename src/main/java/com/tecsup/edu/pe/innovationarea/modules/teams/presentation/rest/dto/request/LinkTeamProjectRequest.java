package com.tecsup.edu.pe.innovationarea.modules.teams.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record LinkTeamProjectRequest(
        @NotNull
        UUID projectId
) {
}
