package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangeProjectStatusRequest(
        @NotBlank @Size(max = 30) String status,
        @Size(max = 500) String reason
) {
}
