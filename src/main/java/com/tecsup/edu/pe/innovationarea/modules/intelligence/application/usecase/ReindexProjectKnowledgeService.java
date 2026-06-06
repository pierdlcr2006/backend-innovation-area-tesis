package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.ReindexProjectKnowledgeCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ProjectKnowledgeReindexResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ReindexProjectKnowledgeUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.EmbeddingGenerationPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectPdfDocumentContentPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectKnowledgeSourcePort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectKnowledgeVectorPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ProjectKnowledgeChunk;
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
public class ReindexProjectKnowledgeService implements ReindexProjectKnowledgeUseCase {

    private static final int CHUNK_SIZE = 1800;
    private static final int CHUNK_OVERLAP = 250;

    private final ProjectKnowledgeSourcePort sourcePort;
    private final ProjectPdfDocumentContentPort pdfDocumentContentPort;
    private final EmbeddingGenerationPort embeddingGeneration;
    private final ProjectKnowledgeVectorPort vectorPort;
    private final Clock clock;

    public ReindexProjectKnowledgeService(ProjectKnowledgeSourcePort sourcePort, ProjectPdfDocumentContentPort pdfDocumentContentPort, EmbeddingGenerationPort embeddingGeneration, ProjectKnowledgeVectorPort vectorPort, Clock clock) {
        this.sourcePort = sourcePort;
        this.pdfDocumentContentPort = pdfDocumentContentPort;
        this.embeddingGeneration = embeddingGeneration;
        this.vectorPort = vectorPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectKnowledgeReindexResult reindex(ReindexProjectKnowledgeCommand command) {
        var sources = sourcePort.collectProjectKnowledge(command.projectId());
        if (sources.isEmpty()) {
            throw new ResourceNotFoundException("PROJECT_NOT_FOUND", "Project was not found");
        }

        var indexedAt = clock.instant();
        List<ProjectKnowledgeChunk> chunks = new ArrayList<>();
        for (var source : sources) {
            var splitContent = split(source.content());
            for (int index = 0; index < splitContent.size(); index++) {
                String chunkContent = splitContent.get(index);
                var embedding = embeddingGeneration.embedDocument(source.sourceName(), chunkContent);
                chunks.add(ProjectKnowledgeChunk.fromSource(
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

        var pdfPages = pdfDocumentContentPort.findProjectPdfPages(command.projectId());
        for (var pdfPage : pdfPages) {
            var source = pdfPage.source();
            var embedding = embeddingGeneration.embedPdfDocument(source.sourceName(), pdfPage.content(), pdfPage.contentType());
            chunks.add(ProjectKnowledgeChunk.fromSource(
                    source,
                    source.content(),
                    embedding,
                    sha256(source.sourceType().name() + ":" + source.sourceId() + ":page:" + pdfPage.pageNumber() + ":" + sha256(pdfPage.content())),
                    Math.max(pdfPage.pageNumber() - 1, 0),
                    embeddingGeneration.model(),
                    indexedAt
            ));
        }

        vectorPort.replaceProjectChunks(command.projectId(), chunks);
        return new ProjectKnowledgeReindexResult(command.projectId(), sources.size() + pdfPages.size(), chunks.size(), embeddingGeneration.model(), indexedAt);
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
