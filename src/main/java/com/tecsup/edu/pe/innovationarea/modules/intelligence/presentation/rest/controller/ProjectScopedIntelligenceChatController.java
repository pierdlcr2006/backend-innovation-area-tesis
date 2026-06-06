package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ListProjectIntelligenceChatSessionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.StartProjectIntelligenceChatUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.request.StartProjectChatSessionRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ChatSessionResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.mapper.ProjectIntelligenceRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/intelligence/projects/{projectId:[0-9a-fA-F\\-]{36}}/chat")
@Tag(name = "Project Intelligence Chat", description = "Project-scoped RAG chat sessions over indexed innovation project knowledge.")
public class ProjectScopedIntelligenceChatController {

    private final StartProjectIntelligenceChatUseCase startChatSessionUseCase;
    private final ListProjectIntelligenceChatSessionsUseCase listChatSessionsUseCase;

    public ProjectScopedIntelligenceChatController(StartProjectIntelligenceChatUseCase startChatSessionUseCase, ListProjectIntelligenceChatSessionsUseCase listChatSessionsUseCase) {
        this.startChatSessionUseCase = startChatSessionUseCase;
        this.listChatSessionsUseCase = listChatSessionsUseCase;
    }

    @PostMapping("/sessions")
    @PreAuthorize("hasAuthority('AI_PROJECT_CHAT')")
    @Operation(summary = "Create project-scoped intelligence chat session")
    public ResponseEntity<ApiResponse<ChatSessionResponse>> start(@PathVariable UUID projectId, @Valid @RequestBody(required = false) StartProjectChatSessionRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = startChatSessionUseCase.start(ProjectIntelligenceRestMapper.toCommand(request, actor.id(), projectId));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ProjectIntelligenceRestMapper.toResponse(result)));
    }

    @GetMapping("/sessions")
    @PreAuthorize("hasAuthority('AI_PROJECT_CHAT')")
    @Operation(summary = "List own intelligence chat sessions for a project")
    public ResponseEntity<ApiResponse<List<ChatSessionResponse>>> list(@PathVariable UUID projectId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = listChatSessionsUseCase.listByProject(actor.id(), projectId).stream()
                .map(ProjectIntelligenceRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
