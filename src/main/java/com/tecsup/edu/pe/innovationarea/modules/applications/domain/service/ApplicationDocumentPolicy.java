package com.tecsup.edu.pe.innovationarea.modules.applications.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationDocumentType;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ApplicationDocumentPolicy {

    public static final long MAX_FILE_SIZE_BYTES = 10L * 1024L * 1024L;

    private static final Map<ApplicationDocumentType, Map<String, Set<String>>> ALLOWED_FORMATS = Map.of(
            ApplicationDocumentType.PROPOSAL, Map.of(
                    "pdf", Set.of("application/pdf"),
                    "docx", Set.of("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
            ),
            ApplicationDocumentType.ANNEX, Map.of(
                    "pdf", Set.of("application/pdf"),
                    "docx", Set.of("application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
                    "xlsx", Set.of("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            ),
            ApplicationDocumentType.EVIDENCE, Map.of(
                    "pdf", Set.of("application/pdf"),
                    "png", Set.of("image/png"),
                    "jpg", Set.of("image/jpeg"),
                    "jpeg", Set.of("image/jpeg")
            )
    );

    private ApplicationDocumentPolicy() {
    }

    public static void validate(ApplicationDocumentType documentType, String fileName, String contentType,
                                long size, Object content) {
        if (content == null || size <= 0) {
            throw new BusinessException("APPLICATION_EMPTY_DOCUMENT", "El archivo de la postulacion es obligatorio");
        }
        if (size > MAX_FILE_SIZE_BYTES) {
            throw new BusinessException("APPLICATION_DOCUMENT_TOO_LARGE",
                    "El archivo supera el limite permitido de 10 MB");
        }
        if (fileName == null || fileName.isBlank()) {
            throw new BusinessException("APPLICATION_DOCUMENT_NAME_REQUIRED", "El nombre del archivo es obligatorio");
        }
        String extension = extensionOf(fileName);
        String normalizedContentType = contentType == null ? "" : contentType.trim().toLowerCase(Locale.ROOT);
        Map<String, Set<String>> formats = ALLOWED_FORMATS.get(documentType);
        if (!formats.containsKey(extension) || !formats.get(extension).contains(normalizedContentType)) {
            throw new BusinessException("APPLICATION_DOCUMENT_TYPE_NOT_ALLOWED",
                    "El formato del archivo no esta permitido para el tipo de documento " + documentType.name());
        }
    }

    public static Set<String> allowedExtensions(ApplicationDocumentType documentType) {
        return ALLOWED_FORMATS.get(documentType).keySet();
    }

    public static Set<String> allowedContentTypes(ApplicationDocumentType documentType) {
        return ALLOWED_FORMATS.get(documentType).values().stream().flatMap(Set::stream).collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    private static String extensionOf(String fileName) {
        int separator = fileName.lastIndexOf('.');
        return separator < 0 ? "" : fileName.substring(separator + 1).toLowerCase(Locale.ROOT);
    }
}
