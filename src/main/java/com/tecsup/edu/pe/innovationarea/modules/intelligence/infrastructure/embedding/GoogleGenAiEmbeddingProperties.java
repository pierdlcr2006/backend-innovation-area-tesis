package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.embedding;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "intelligence.embeddings.google")
public record GoogleGenAiEmbeddingProperties(
        String apiKey,
        String baseUrl,
        String model,
        int dimensions
) {
    public GoogleGenAiEmbeddingProperties {
        baseUrl = baseUrl == null || baseUrl.isBlank() ? "https://generativelanguage.googleapis.com/v1beta" : baseUrl;
        model = model == null || model.isBlank() ? "gemini-embedding-2" : normalizeModel(model);
        dimensions = dimensions <= 0 ? 1536 : dimensions;
    }

    private static String normalizeModel(String value) {
        return value.startsWith("models/") ? value.substring("models/".length()) : value;
    }
}
