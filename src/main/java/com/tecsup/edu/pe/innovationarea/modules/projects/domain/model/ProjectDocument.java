package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.DocumentId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;

import java.time.Instant;
import java.util.Objects;

public class ProjectDocument {

    private final DocumentId id;
    private final String fileName;
    private final String fileUrl;
    private final String contentType;
    private final long size;
    private final ProjectDocumentType documentType;
    private final UserId uploadedBy;
    private final Instant uploadedAt;

    public ProjectDocument(DocumentId id, String fileName, String fileUrl, String contentType, long size, ProjectDocumentType documentType, UserId uploadedBy, Instant uploadedAt) {
        this.id = Objects.requireNonNull(id, "Document id is required");
        this.fileName = requireText(fileName, "File name is required");
        this.fileUrl = requireText(fileUrl, "File URL is required");
        this.contentType = blankToNull(contentType);
        this.size = Math.max(size, 0);
        this.documentType = Objects.requireNonNull(documentType, "Document type is required");
        this.uploadedBy = Objects.requireNonNull(uploadedBy, "Uploader is required");
        this.uploadedAt = Objects.requireNonNull(uploadedAt, "Uploaded date is required");
    }

    public static ProjectDocument create(String fileName, String fileUrl, String contentType, long size, ProjectDocumentType documentType, UserId uploadedBy, Instant now) {
        return new ProjectDocument(DocumentId.newId(), fileName, fileUrl, contentType, size, documentType, uploadedBy, now);
    }

    public DocumentId id() {
        return id;
    }

    public String fileName() {
        return fileName;
    }

    public String fileUrl() {
        return fileUrl;
    }

    public String contentType() {
        return contentType;
    }

    public long size() {
        return size;
    }

    public ProjectDocumentType documentType() {
        return documentType;
    }

    public UserId uploadedBy() {
        return uploadedBy;
    }

    public Instant uploadedAt() {
        return uploadedAt;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
