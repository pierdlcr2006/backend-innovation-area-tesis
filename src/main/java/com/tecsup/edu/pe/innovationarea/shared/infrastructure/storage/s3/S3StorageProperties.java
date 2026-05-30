package com.tecsup.edu.pe.innovationarea.shared.infrastructure.storage.s3;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "shared.storage.s3")
public record S3StorageProperties(
        String bucket,
        String region,
        String publicBaseUrl
) {

    public S3StorageProperties {
        region = region == null || region.isBlank() ? "us-east-1" : region.trim();
        publicBaseUrl = publicBaseUrl == null ? null : publicBaseUrl.trim();
    }
}
