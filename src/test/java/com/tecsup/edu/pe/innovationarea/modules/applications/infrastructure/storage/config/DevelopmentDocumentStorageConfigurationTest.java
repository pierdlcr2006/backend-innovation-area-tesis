package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.storage.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertySourcesPropertyResolver;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DevelopmentDocumentStorageConfigurationTest {

    @Test
    void usesLocalStorageForProjectAndApplicationDocumentsByDefault() throws IOException {
        var resolver = resolver("dev", Map.of());

        assertThat(resolver.getProperty("projects.documents.storage.provider")).isEqualTo("local");
        assertThat(resolver.getProperty("applications.documents.storage.provider")).isEqualTo("local");
    }

    @Test
    void sharedSelectorControlsBothModules() throws IOException {
        var dev = resolver("dev", Map.of("DOCUMENT_STORAGE_PROVIDER", "s3"));
        var prod = resolver("prod", Map.of("DOCUMENT_STORAGE_PROVIDER", "local"));

        assertThat(dev.getProperty("projects.documents.storage.provider")).isEqualTo("s3");
        assertThat(dev.getProperty("applications.documents.storage.provider")).isEqualTo("s3");
        assertThat(prod.getProperty("projects.documents.storage.provider")).isEqualTo("local");
        assertThat(prod.getProperty("applications.documents.storage.provider")).isEqualTo("local");
    }

    @Test
    void keepsS3AsProductionDefault() throws IOException {
        var resolver = resolver("prod", Map.of());

        assertThat(resolver.getProperty("projects.documents.storage.provider")).isEqualTo("s3");
        assertThat(resolver.getProperty("applications.documents.storage.provider")).isEqualTo("s3");
    }

    private PropertySourcesPropertyResolver resolver(String profile, Map<String, Object> overrides) throws IOException {
        var sources = new MutablePropertySources();
        sources.addFirst(new MapPropertySource("overrides", overrides));
        new YamlPropertySourceLoader().load("application-" + profile,
                new ClassPathResource("application-" + profile + ".yml")).forEach(sources::addLast);
        return new PropertySourcesPropertyResolver(sources);
    }
}
