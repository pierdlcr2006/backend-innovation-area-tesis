package com.tecsup.edu.pe.innovationarea.modules.projects.domain.service;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ProjectDocumentPolicy {

    public static final long MAX_FILE_SIZE_BYTES = 25L * 1024L * 1024L;

    private static final Map<String, Set<String>> ALLOWED_TYPES = Map.ofEntries(
            Map.entry("pdf", Set.of("application/pdf")),
            Map.entry("png", Set.of("image/png")),
            Map.entry("jpg", Set.of("image/jpeg")),
            Map.entry("jpeg", Set.of("image/jpeg")),
            Map.entry("docx", Set.of("application/vnd.openxmlformats-officedocument.wordprocessingml.document")),
            Map.entry("xlsx", Set.of("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")),
            Map.entry("csv", Set.of("text/csv", "application/csv", "text/plain", "application/vnd.ms-excel")),
            Map.entry("txt", Set.of("text/plain")),
            Map.entry("pptx", Set.of("application/vnd.openxmlformats-officedocument.presentationml.presentation")),
            Map.entry("webp", Set.of("image/webp")),
            Map.entry("zip", Set.of("application/zip", "application/x-zip-compressed"))
    );

    private ProjectDocumentPolicy() {
    }

    public static void validate(String fileName, String contentType, long size) {
        if (size <= 0 || size > MAX_FILE_SIZE_BYTES) {
            throw new BusinessException("PROJECT_DOCUMENT_SIZE_INVALID", "El archivo debe tener entre 1 byte y 25 MB");
        }
        String name = fileName == null ? "" : fileName.toLowerCase(Locale.ROOT);
        int dot = name.lastIndexOf('.');
        String extension = dot < 0 ? "" : name.substring(dot + 1);
        String mime = contentType == null ? "" : contentType.trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.getOrDefault(extension, Set.of()).contains(mime)) {
            throw new BusinessException("PROJECT_DOCUMENT_TYPE_INVALID", "Tipo de archivo no permitido; use PDF, PNG, JPEG, WebP, DOCX, XLSX, CSV, TXT, PPTX o ZIP");
        }
    }
}
