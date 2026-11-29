package com.tecsup.edu.pe.innovationarea.shared.infrastructure.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.core.io.support.SpringFactoriesLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentStorageProviderEnvironmentPostProcessorTest {

    private final DocumentStorageProviderEnvironmentPostProcessor processor =
            new DocumentStorageProviderEnvironmentPostProcessor();

    @Test
    void isRegisteredForSpringBootStartup() {
        assertThat(SpringFactoriesLoader.loadFactoryNames(EnvironmentPostProcessor.class,
                getClass().getClassLoader())).contains(DocumentStorageProviderEnvironmentPostProcessor.class.getName());
    }

    @Test
    void loadsOnlySharedSelectorFromDotenv(@TempDir Path directory) throws IOException {
        Path dotenv = directory.resolve(".env");
        Files.writeString(dotenv, "PROJECT_DOCUMENT_STORAGE_ROOT=/app/data/project-documents\n"
                + "APPLICATION_DOCUMENT_STORAGE_PROVIDER=s3\n"
                + "DOCUMENT_STORAGE_PROVIDER=\"s3\"\n");
        var environment = new MockEnvironment();

        processor.apply(environment, dotenv);
        new YamlPropertySourceLoader().load("application-dev", new ClassPathResource("application-dev.yml"))
                .forEach(environment.getPropertySources()::addLast);

        assertThat(environment.getProperty("DOCUMENT_STORAGE_PROVIDER")).isEqualTo("s3");
        assertThat(environment.getProperty("projects.documents.storage.provider")).isEqualTo("s3");
        assertThat(environment.getProperty("applications.documents.storage.provider")).isEqualTo("s3");
        assertThat(environment.getProperty("PROJECT_DOCUMENT_STORAGE_ROOT")).isNull();
        assertThat(environment.getProperty("APPLICATION_DOCUMENT_STORAGE_PROVIDER")).isNull();
    }

    @Test
    void systemPropertyWinsOverDotenv(@TempDir Path directory) throws IOException {
        Path dotenv = directory.resolve(".env");
        Files.writeString(dotenv, "DOCUMENT_STORAGE_PROVIDER=s3\n");
        var environment = new MockEnvironment().withProperty("DOCUMENT_STORAGE_PROVIDER", "local");

        processor.apply(environment, dotenv);

        assertThat(environment.getProperty("DOCUMENT_STORAGE_PROVIDER")).isEqualTo("local");
    }

    @Test
    void rejectsInvalidSelector(@TempDir Path directory) throws IOException {
        Path dotenv = directory.resolve(".env");
        Files.writeString(dotenv, "DOCUMENT_STORAGE_PROVIDER=other\n");

        assertThatThrownBy(() -> processor.apply(new MockEnvironment(), dotenv))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("local o s3");
    }
}
