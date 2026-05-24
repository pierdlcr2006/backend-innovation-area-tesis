package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record AddProjectMemberRequest(
        @NotNull UUID userId,
        @Size(max = 30) String role
) {
}
