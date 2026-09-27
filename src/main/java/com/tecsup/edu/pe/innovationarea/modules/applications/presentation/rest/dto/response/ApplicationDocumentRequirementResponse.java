package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record ApplicationDocumentRequirementResponse(
        @Schema(description = "Tipo logico de documento", example = "PROPOSAL") String documentType,
        @Schema(description = "Tamano maximo por archivo en bytes", example = "10485760") long maxFileSizeBytes,
        @Schema(description = "Extensiones admitidas") List<String> allowedExtensions,
        @Schema(description = "Tipos MIME admitidos") List<String> allowedContentTypes
) {
}
