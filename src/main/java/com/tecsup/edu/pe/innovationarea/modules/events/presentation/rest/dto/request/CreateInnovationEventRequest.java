package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateInnovationEventRequest(
        @NotBlank @Size(max = 40) String type,
        @NotBlank @Size(max = 180) String name,
        @Size(max = 1200) String description
) {
}
