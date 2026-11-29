package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ListApplicationKnowledgeChunksUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ReindexApplicationKnowledgeUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ApplicationKnowledgeChunkResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ApplicationKnowledgeReindexResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.mapper.ApplicationIntelligenceRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/intelligence/applications/{applicationId:[0-9a-fA-F\\-]{36}}/knowledge")
@Tag(name = "Application Intelligence Knowledge", description = "Application knowledge indexing and vectorized sources for RAG.")
public class ApplicationIntelligenceKnowledgeController {

    private final ReindexApplicationKnowledgeUseCase reindexApplicationKnowledgeUseCase;
    private final ListApplicationKnowledgeChunksUseCase listApplicationKnowledgeChunksUseCase;

    public ApplicationIntelligenceKnowledgeController(ReindexApplicationKnowledgeUseCase reindexApplicationKnowledgeUseCase, ListApplicationKnowledgeChunksUseCase listApplicationKnowledgeChunksUseCase) {
        this.reindexApplicationKnowledgeUseCase = reindexApplicationKnowledgeUseCase;
        this.listApplicationKnowledgeChunksUseCase = listApplicationKnowledgeChunksUseCase;
    }

    @PostMapping("/reindex")
    @PreAuthorize("hasAuthority('AI_KNOWLEDGE_INDEX')")
    @Operation(summary = "Reindex application knowledge for RAG retrieval")
    public ResponseEntity<ApiResponse<ApplicationKnowledgeReindexResponse>> reindex(@PathVariable UUID applicationId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = reindexApplicationKnowledgeUseCase.reindex(ApplicationIntelligenceRestMapper.toReindexCommand(applicationId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ApplicationIntelligenceRestMapper.toResponse(result)));
    }

    @GetMapping("/chunks")
    @PreAuthorize("hasAuthority('AI_KNOWLEDGE_READ')")
    @Operation(summary = "List active application knowledge chunks")
    public ResponseEntity<ApiResponse<List<ApplicationKnowledgeChunkResponse>>> listChunks(@PathVariable UUID applicationId) {
        var chunks = listApplicationKnowledgeChunksUseCase.list(applicationId).stream()
                .map(ApplicationIntelligenceRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(chunks));
    }
}
