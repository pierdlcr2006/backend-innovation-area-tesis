package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record AddProjectDocumentRequest(
        @NotBlank @Size(max = 240) String fileName,
        @NotBlank @Size(max = 700) String fileUrl,
        @Size(max = 120) String contentType,
        @PositiveOrZero long size,
        @Size(max = 40) String documentType
) {
}
