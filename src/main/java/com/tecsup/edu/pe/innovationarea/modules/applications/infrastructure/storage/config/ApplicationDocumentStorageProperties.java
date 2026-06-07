package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "applications.documents.storage")
public record ApplicationDocumentStorageProperties(
        String provider,
        String rootPath,
        String publicBaseUrl,
        String bucket,
        String keyPrefix,
        long presignedUrlTtlMinutes
) {

    public ApplicationDocumentStorageProperties {
        provider = provider == null || provider.isBlank() ? "local" : provider.trim().toLowerCase();
        rootPath = rootPath == null || rootPath.isBlank() ? "./data/application-documents" : rootPath;
        publicBaseUrl = publicBaseUrl == null || publicBaseUrl.isBlank() ? "/api/files/application-documents" : trimTrailingSlash(publicBaseUrl);
        bucket = bucket == null ? null : bucket.trim();
        keyPrefix = keyPrefix == null || keyPrefix.isBlank() ? "innovation-area" : trimSlashes(keyPrefix);
        presignedUrlTtlMinutes = presignedUrlTtlMinutes <= 0 ? 10 : presignedUrlTtlMinutes;
    }

    private static String trimTrailingSlash(String value) {
        String trimmed = value.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private static String trimSlashes(String value) {
        String trimmed = value.trim();
        while (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1);
        }
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed.isBlank() ? "innovation-area" : trimmed;
    }
}
