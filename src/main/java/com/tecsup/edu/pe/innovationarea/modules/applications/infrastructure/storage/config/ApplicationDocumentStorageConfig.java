package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ApplicationDocumentStorageProperties.class)
public class ApplicationDocumentStorageConfig {
}
