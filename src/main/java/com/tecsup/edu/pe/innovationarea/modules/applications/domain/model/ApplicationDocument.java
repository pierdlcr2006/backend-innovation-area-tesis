package com.tecsup.edu.pe.innovationarea.modules.applications.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ApplicationDocument(
        UUID id,
        String fileName,
        String fileUrl,
        String contentType,
        long fileSize,
        ApplicationDocumentType documentType,
        UUID uploadedBy,
        Instant uploadedAt
) {

    public ApplicationDocument {
        id = Objects.requireNonNull(id, "Application document id is required");
        fileName = ProjectApplication.requireText(fileName, "Application document file name is required");
        fileUrl = ProjectApplication.requireText(fileUrl, "Application document URL is required");
        contentType = ProjectApplication.blankToNull(contentType);
        if (fileSize < 0) {
            throw new IllegalArgumentException("Application document size cannot be negative");
        }
        documentType = Objects.requireNonNull(documentType, "Application document type is required");
        uploadedBy = Objects.requireNonNull(uploadedBy, "Application document uploader is required");
        uploadedAt = Objects.requireNonNull(uploadedAt, "Application document upload date is required");
    }

    public static ApplicationDocument create(String fileName, String fileUrl, String contentType, long fileSize,
                                             ApplicationDocumentType documentType, UUID uploadedBy, Instant now) {
        return new ApplicationDocument(UUID.randomUUID(), fileName, fileUrl, contentType, fileSize, documentType,
                uploadedBy, now);
    }
}
