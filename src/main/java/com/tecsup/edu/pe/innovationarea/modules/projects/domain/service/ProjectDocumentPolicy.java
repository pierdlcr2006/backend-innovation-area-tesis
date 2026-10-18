package com.tecsup.edu.pe.innovationarea.modules.projects.domain.service;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ProjectDocumentPolicy {

    public static final long MAX_FILE_SIZE_BYTES = 25L * 1024L * 1024L;

    private static final Map<String, Set<String>> ALLOWED_TYPES = Map.of(
            "pdf", Set.of("application/pdf"),
            "png", Set.of("image/png"),
            "jpg", Set.of("image/jpeg"),
            "jpeg", Set.of("image/jpeg"),
            "docx", Set.of("application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
            "xlsx", Set.of("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
            "zip", Set.of("application/zip", "application/x-zip-compressed")
    );

    private ProjectDocumentPolicy() {
    }

    public static void validate(String fileName, String contentType, long size) {
        if (size <= 0 || size > MAX_FILE_SIZE_BYTES) {
            throw new BusinessException("PROJECT_DOCUMENT_SIZE_INVALID", "El entregable debe tener entre 1 byte y 25 MB");
        }
        String name = fileName == null ? "" : fileName.toLowerCase(Locale.ROOT);
        int dot = name.lastIndexOf('.');
        String extension = dot < 0 ? "" : name.substring(dot + 1);
        String mime = contentType == null ? "" : contentType.trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.getOrDefault(extension, Set.of()).contains(mime)) {
            throw new BusinessException("PROJECT_DOCUMENT_TYPE_INVALID", "Tipo de entregable no permitido; use PDF, PNG, JPEG, DOCX, XLSX o ZIP");
        }
    }
}
