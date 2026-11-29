package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.embedding;

import com.fasterxml.jackson.databind.JsonNode;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.EmbeddingGenerationPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Component
public class GoogleGenAiEmbeddingAdapter implements EmbeddingGenerationPort {

    private static final Logger log = LoggerFactory.getLogger(GoogleGenAiEmbeddingAdapter.class);

    private final GoogleGenAiEmbeddingProperties properties;
    private final RestClient restClient;

    public GoogleGenAiEmbeddingAdapter(GoogleGenAiEmbeddingProperties properties, RestClient.Builder restClientBuilder) {
        this.properties = properties;
        this.restClient = restClientBuilder.baseUrl(properties.baseUrl()).build();
    }

    @Override
    public List<Double> embedDocument(String title, String content) {
        return embedText("title: " + titleOrNone(title) + " | text: " + content);
    }

    @Override
    public List<Double> embedPdfDocument(String title, byte[] content, String contentType) {
        if (content == null || content.length == 0) {
            throw new BusinessException("AI_EMPTY_PDF_DOCUMENT", "PDF document content is required for embedding");
        }
        return embed(Map.of(
                "content", Map.of("parts", List.of(
                        Map.of("text", "title: " + titleOrNone(title) + " | text: PDF document for application intelligence retrieval"),
                        Map.of("inline_data", Map.of(
                                "mime_type", normalizePdfContentType(contentType),
                                "data", Base64.getEncoder().encodeToString(content)
                        ))
                )),
                "output_dimensionality", properties.dimensions()
        ));
    }

    @Override
    public List<Double> embedQuery(String query) {
        return embedText("task: question answering | query: " + query);
    }

    @Override
    public String model() {
        return properties.model();
    }

    private List<Double> embedText(String text) {
        return embed(Map.of(
                "content", Map.of("parts", List.of(Map.of("text", text))),
                "output_dimensionality", properties.dimensions()
        ));
    }

    private List<Double> embed(Map<String, Object> body) {
        if (properties.apiKey() == null || properties.apiKey().isBlank()) {
            throw new BusinessException("AI_EMBEDDING_API_KEY_MISSING", "Google GenAI API key is required to generate embeddings");
        }
        try {
            JsonNode response = restClient.post()
                    .uri("/models/{model}:embedContent", properties.model())
                    .header("x-goog-api-key", properties.apiKey())
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);
            return values(response);
        } catch (RestClientResponseException exception) {
            log.warn("Google GenAI embedding request failed. status={}, responseBody={}",
                    exception.getStatusCode().value(),
                    exception.getResponseBodyAsString());
            if (exception.getStatusCode().value() == 429) {
                throw new BusinessException("AI_EMBEDDING_QUOTA_EXCEEDED", "Google GenAI embedding quota exceeded");
            }
            throw new BusinessException("AI_EMBEDDING_PROVIDER_ERROR", "Google GenAI embedding request failed");
        }
    }

    private List<Double> values(JsonNode response) {
        if (response == null) {
            throw new BusinessException("AI_EMBEDDING_EMPTY_RESPONSE", "Google GenAI embedding response was empty");
        }
        JsonNode values = response.path("embedding").path("values");
        if (!values.isArray()) {
            JsonNode embeddings = response.path("embeddings");
            if (embeddings.isArray() && !embeddings.isEmpty()) {
                values = embeddings.get(0).path("values");
            }
        }
        if (!values.isArray()) {
            throw new BusinessException("AI_EMBEDDING_INVALID_RESPONSE", "Google GenAI embedding response does not contain vector values");
        }
        List<Double> vector = new ArrayList<>();
        values.forEach(value -> vector.add(value.asDouble()));
        if (vector.isEmpty()) {
            throw new BusinessException("AI_EMBEDDING_EMPTY_VECTOR", "Google GenAI returned an empty embedding vector");
        }
        return vector;
    }

    private static String titleOrNone(String value) {
        return value == null || value.isBlank() ? "none" : value.trim();
    }

    private static String normalizePdfContentType(String value) {
        return value == null || value.isBlank() ? "application/pdf" : value.trim();
    }
}
