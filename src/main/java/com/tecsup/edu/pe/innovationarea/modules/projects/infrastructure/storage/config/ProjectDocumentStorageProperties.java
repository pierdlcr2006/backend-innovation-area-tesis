package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "projects.documents.storage")
public record ProjectDocumentStorageProperties(
        String rootPath,
        String publicBaseUrl
) {

    public ProjectDocumentStorageProperties {
        rootPath = rootPath == null || rootPath.isBlank() ? "./data/project-documents" : rootPath;
        publicBaseUrl = publicBaseUrl == null || publicBaseUrl.isBlank() ? "/api/files/project-documents" : trimTrailingSlash(publicBaseUrl);
    }

    private static String trimTrailingSlash(String value) {
        String trimmed = value.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }
}
