package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.storage.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class ProjectDocumentResourceConfig implements WebMvcConfigurer {

    private final ProjectDocumentStorageProperties properties;

    public ProjectDocumentResourceConfig(ProjectDocumentStorageProperties properties) {
        this.properties = properties;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path root = Path.of(properties.rootPath()).toAbsolutePath().normalize();
        String location = root.toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        registry.addResourceHandler("/files/project-documents/**")
                .addResourceLocations(location);
    }
}
