package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result;

import java.util.List;

public record ApplicationDocumentRequirementResult(
        String documentType,
        long maxFileSizeBytes,
        List<String> allowedExtensions,
        List<String> allowedContentTypes
) {
}
