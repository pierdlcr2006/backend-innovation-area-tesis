package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ListProjectKnowledgeChunksUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ReindexProjectKnowledgeUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ProjectKnowledgeChunkResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ProjectKnowledgeReindexResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.mapper.ProjectIntelligenceRestMapper;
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
@RequestMapping("/v1/intelligence/projects/{projectId:[0-9a-fA-F\\-]{36}}/knowledge")
@Tag(name = "Project Intelligence Knowledge", description = "Project knowledge indexing and vectorized sources for RAG.")
public class ProjectIntelligenceKnowledgeController {

    private final ReindexProjectKnowledgeUseCase reindexProjectKnowledgeUseCase;
    private final ListProjectKnowledgeChunksUseCase listProjectKnowledgeChunksUseCase;

    public ProjectIntelligenceKnowledgeController(ReindexProjectKnowledgeUseCase reindexProjectKnowledgeUseCase, ListProjectKnowledgeChunksUseCase listProjectKnowledgeChunksUseCase) {
        this.reindexProjectKnowledgeUseCase = reindexProjectKnowledgeUseCase;
        this.listProjectKnowledgeChunksUseCase = listProjectKnowledgeChunksUseCase;
    }

    @PostMapping("/reindex")
    @PreAuthorize("hasAuthority('AI_KNOWLEDGE_INDEX')")
    @Operation(summary = "Reindex project knowledge for RAG retrieval")
    public ResponseEntity<ApiResponse<ProjectKnowledgeReindexResponse>> reindex(@PathVariable UUID projectId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = reindexProjectKnowledgeUseCase.reindex(ProjectIntelligenceRestMapper.toReindexCommand(projectId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectIntelligenceRestMapper.toResponse(result)));
    }

    @GetMapping("/chunks")
    @PreAuthorize("hasAuthority('AI_KNOWLEDGE_READ')")
    @Operation(summary = "List active project knowledge chunks")
    public ResponseEntity<ApiResponse<List<ProjectKnowledgeChunkResponse>>> listChunks(@PathVariable UUID projectId) {
        var chunks = listProjectKnowledgeChunksUseCase.list(projectId).stream()
                .map(ProjectIntelligenceRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(chunks));
    }
}
