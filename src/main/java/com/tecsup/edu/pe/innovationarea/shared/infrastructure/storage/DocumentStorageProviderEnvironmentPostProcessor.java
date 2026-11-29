package com.tecsup.edu.pe.innovationarea.shared.infrastructure.storage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Carga solo el selector de storage del .env, sin importar otras claves. */
public class DocumentStorageProviderEnvironmentPostProcessor implements EnvironmentPostProcessor {

    static final String PROPERTY = "DOCUMENT_STORAGE_PROVIDER";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        apply(environment, Path.of(".env"));
    }

    void apply(ConfigurableEnvironment environment, Path dotenv) {
        if (environment.containsProperty(PROPERTY)) {
            return;
        }
        readProvider(dotenv).ifPresent(provider -> environment.getPropertySources().addLast(
                new MapPropertySource("documentStorageDotenv", Map.of(PROPERTY, provider))));
    }

    private Optional<String> readProvider(Path dotenv) {
        if (!Files.isRegularFile(dotenv)) {
            return Optional.empty();
        }
        try {
            String provider = null;
            for (String line : Files.readAllLines(dotenv, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                int separator = trimmed.indexOf('=');
                if (separator < 0 || !PROPERTY.equals(trimmed.substring(0, separator).trim())) {
                    continue;
                }
                String value = trimmed.substring(separator + 1).trim();
                if (value.length() >= 2 && ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                }
                provider = value.toLowerCase(Locale.ROOT);
            }
            if (provider != null && !provider.equals("local") && !provider.equals("s3")) {
                throw new IllegalArgumentException("DOCUMENT_STORAGE_PROVIDER debe ser local o s3");
            }
            return Optional.ofNullable(provider);
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo leer el archivo .env", exception);
        }
    }
}
