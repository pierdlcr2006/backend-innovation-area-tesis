package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.ReindexApplicationKnowledgeCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ApplicationKnowledgeReindexResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ReindexApplicationKnowledgeUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.EmbeddingGenerationPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationPdfDocumentContentPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationKnowledgeSourcePort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationKnowledgeVectorPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ApplicationKnowledgeChunk;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

@Service
public class ReindexApplicationKnowledgeService implements ReindexApplicationKnowledgeUseCase {

    private static final int CHUNK_SIZE = 1800;
    private static final int CHUNK_OVERLAP = 250;

    private final ApplicationKnowledgeSourcePort sourcePort;
    private final ApplicationPdfDocumentContentPort pdfDocumentContentPort;
    private final EmbeddingGenerationPort embeddingGeneration;
    private final ApplicationKnowledgeVectorPort vectorPort;
    private final Clock clock;

    public ReindexApplicationKnowledgeService(ApplicationKnowledgeSourcePort sourcePort, ApplicationPdfDocumentContentPort pdfDocumentContentPort, EmbeddingGenerationPort embeddingGeneration, ApplicationKnowledgeVectorPort vectorPort, Clock clock) {
        this.sourcePort = sourcePort;
        this.pdfDocumentContentPort = pdfDocumentContentPort;
        this.embeddingGeneration = embeddingGeneration;
        this.vectorPort = vectorPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ApplicationKnowledgeReindexResult reindex(ReindexApplicationKnowledgeCommand command) {
        var sources = sourcePort.collectApplicationKnowledge(command.applicationId());
        if (sources.isEmpty()) {
            throw new ResourceNotFoundException("APPLICATION_NOT_FOUND", "Application was not found");
        }

        var indexedAt = clock.instant();
        List<ApplicationKnowledgeChunk> chunks = new ArrayList<>();
        for (var source : sources) {
            var splitContent = split(source.content());
            for (int index = 0; index < splitContent.size(); index++) {
                String chunkContent = splitContent.get(index);
                var embedding = embeddingGeneration.embedDocument(source.sourceName(), chunkContent);
                chunks.add(ApplicationKnowledgeChunk.fromSource(
                        source,
                        chunkContent,
                        embedding,
                        sha256(source.sourceType().name() + ":" + source.sourceId() + ":" + index + ":" + chunkContent),
                        index,
                        embeddingGeneration.model(),
                        indexedAt
                ));
            }
        }

        var pdfPages = pdfDocumentContentPort.findApplicationPdfPages(command.applicationId());
        for (var pdfPage : pdfPages) {
            var source = pdfPage.source();
            var embedding = embeddingGeneration.embedPdfDocument(source.sourceName(), pdfPage.content(), pdfPage.contentType());
            chunks.add(ApplicationKnowledgeChunk.fromSource(
                    source,
                    source.content(),
                    embedding,
                    sha256(source.sourceType().name() + ":" + source.sourceId() + ":page:" + pdfPage.pageNumber() + ":" + sha256(pdfPage.content())),
                    Math.max(pdfPage.pageNumber() - 1, 0),
                    embeddingGeneration.model(),
                    indexedAt
            ));
        }

        vectorPort.replaceApplicationChunks(command.applicationId(), chunks);
        return new ApplicationKnowledgeReindexResult(command.applicationId(), sources.size() + pdfPages.size(), chunks.size(), embeddingGeneration.model(), indexedAt);
    }

    private static List<String> split(String content) {
        String normalized = content == null ? "" : content.replaceAll("\\s+", " ").trim();
        if (normalized.isBlank()) {
            return List.of();
        }
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < normalized.length()) {
            int end = Math.min(start + CHUNK_SIZE, normalized.length());
            chunks.add(normalized.substring(start, end));
            if (end == normalized.length()) {
                break;
            }
            start = Math.max(end - CHUNK_OVERLAP, start + 1);
        }
        return chunks;
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 algorithm is not available", exception);
        }
    }

    private static String sha256(byte[] value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 algorithm is not available", exception);
        }
    }
}
