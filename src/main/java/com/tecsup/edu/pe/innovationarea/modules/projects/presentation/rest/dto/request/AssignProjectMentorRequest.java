package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignProjectMentorRequest(
        @NotNull UUID mentorId
) {
}
