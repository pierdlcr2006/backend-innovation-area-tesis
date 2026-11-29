package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ListApplicationIntelligenceChatSessionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.StartApplicationIntelligenceChatUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.request.StartApplicationChatSessionRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ChatSessionResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.mapper.ApplicationIntelligenceRestMapper;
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
@RequestMapping("/v1/intelligence/applications/{applicationId:[0-9a-fA-F\\-]{36}}/chat")
@Tag(name = "Application Intelligence Chat", description = "Application-scoped RAG chat sessions over indexed innovation application knowledge.")
public class ApplicationScopedIntelligenceChatController {

    private final StartApplicationIntelligenceChatUseCase startChatSessionUseCase;
    private final ListApplicationIntelligenceChatSessionsUseCase listChatSessionsUseCase;

    public ApplicationScopedIntelligenceChatController(StartApplicationIntelligenceChatUseCase startChatSessionUseCase, ListApplicationIntelligenceChatSessionsUseCase listChatSessionsUseCase) {
        this.startChatSessionUseCase = startChatSessionUseCase;
        this.listChatSessionsUseCase = listChatSessionsUseCase;
    }

    @PostMapping("/sessions")
    @PreAuthorize("hasAuthority('AI_APPLICATION_CHAT')")
    @Operation(summary = "Create application-scoped intelligence chat session")
    public ResponseEntity<ApiResponse<ChatSessionResponse>> start(@PathVariable UUID applicationId, @Valid @RequestBody(required = false) StartApplicationChatSessionRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = startChatSessionUseCase.start(ApplicationIntelligenceRestMapper.toCommand(request, actor.id(), applicationId));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ApplicationIntelligenceRestMapper.toResponse(result)));
    }

    @GetMapping("/sessions")
    @PreAuthorize("hasAuthority('AI_APPLICATION_CHAT')")
    @Operation(summary = "List own intelligence chat sessions for an application")
    public ResponseEntity<ApiResponse<List<ChatSessionResponse>>> list(@PathVariable UUID applicationId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = listChatSessionsUseCase.listByApplication(actor.id(), applicationId).stream()
                .map(ApplicationIntelligenceRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
