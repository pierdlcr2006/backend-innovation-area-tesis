package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports;

public record UserImportTemplateResult(
        String fileName,
        String contentType,
        byte[] content
) {
}
