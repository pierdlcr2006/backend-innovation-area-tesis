package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSourceResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ChatStreamSink;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ListProjectIntelligenceChatMessagesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ListProjectIntelligenceChatSessionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.StartProjectIntelligenceChatUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.StreamProjectIntelligenceChatUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.request.StartProjectChatSessionRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.request.StreamProjectChatRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ChatMessageResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ChatSessionResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ChatStreamEventResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.mapper.ProjectIntelligenceRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

@RestController
@RequestMapping("/v1/intelligence/chat")
@Tag(name = "Project Intelligence Chat", description = "RAG chat with streaming responses over indexed innovation project knowledge.")
public class ProjectIntelligenceChatController {

    private final StartProjectIntelligenceChatUseCase startChatSessionUseCase;
    private final ListProjectIntelligenceChatSessionsUseCase listChatSessionsUseCase;
    private final ListProjectIntelligenceChatMessagesUseCase listChatMessagesUseCase;
    private final StreamProjectIntelligenceChatUseCase streamChatUseCase;

    public ProjectIntelligenceChatController(StartProjectIntelligenceChatUseCase startChatSessionUseCase, ListProjectIntelligenceChatSessionsUseCase listChatSessionsUseCase, ListProjectIntelligenceChatMessagesUseCase listChatMessagesUseCase, StreamProjectIntelligenceChatUseCase streamChatUseCase) {
        this.startChatSessionUseCase = startChatSessionUseCase;
        this.listChatSessionsUseCase = listChatSessionsUseCase;
        this.listChatMessagesUseCase = listChatMessagesUseCase;
        this.streamChatUseCase = streamChatUseCase;
    }

    @PostMapping("/sessions")
    @PreAuthorize("hasAuthority('AI_PROJECT_CHAT')")
    @Operation(summary = "Create project intelligence chat session")
    public ResponseEntity<ApiResponse<ChatSessionResponse>> start(@Valid @RequestBody(required = false) StartProjectChatSessionRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = startChatSessionUseCase.start(ProjectIntelligenceRestMapper.toCommand(request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ProjectIntelligenceRestMapper.toResponse(result)));
    }

    @GetMapping("/sessions")
    @PreAuthorize("hasAuthority('AI_PROJECT_CHAT')")
    @Operation(summary = "List own project intelligence chat sessions")
    public ResponseEntity<ApiResponse<List<ChatSessionResponse>>> listSessions(@AuthenticationPrincipal AuthenticatedUser actor) {
        var result = listChatSessionsUseCase.list(actor.id()).stream()
                .map(ProjectIntelligenceRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/sessions/{sessionId:[0-9a-fA-F\\-]{36}}/messages")
    @PreAuthorize("hasAuthority('AI_PROJECT_CHAT')")
    @Operation(summary = "List chat session messages")
    public ResponseEntity<ApiResponse<List<ChatMessageResponse>>> listMessages(@PathVariable UUID sessionId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = listChatMessagesUseCase.list(sessionId, actor.id()).stream()
                .map(ProjectIntelligenceRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping(value = "/sessions/{sessionId:[0-9a-fA-F\\-]{36}}/messages/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasAuthority('AI_PROJECT_CHAT')")
    @Operation(summary = "Stream RAG answer for a project intelligence question")
    public SseEmitter stream(@PathVariable UUID sessionId, @Valid @RequestBody StreamProjectChatRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        SseEmitter emitter = new SseEmitter(0L);
        streamChatUseCase.stream(ProjectIntelligenceRestMapper.toCommand(sessionId, request, actor.id()), new SseChatStreamSink(emitter));
        return emitter;
    }

    private static class SseChatStreamSink implements ChatStreamSink {

        private final SseEmitter emitter;
        private final AtomicBoolean completed = new AtomicBoolean(false);

        private SseChatStreamSink(SseEmitter emitter) {
            this.emitter = emitter;
        }

        @Override
        public void token(String token) {
            send("token", ChatStreamEventResponse.token(token));
        }

        @Override
        public void sources(List<ChatSourceResult> sources) {
            send("sources", ChatStreamEventResponse.sources(sources.stream().map(ProjectIntelligenceRestMapper::toResponse).toList()));
        }

        @Override
        public void done(UUID assistantMessageId) {
            send("done", ChatStreamEventResponse.done(assistantMessageId));
            complete();
        }

        @Override
        public void error(Throwable error) {
            send("error", ChatStreamEventResponse.error(error.getMessage()));
            complete();
        }

        private void send(String eventName, ChatStreamEventResponse payload) {
            if (completed.get()) {
                return;
            }
            try {
                emitter.send(SseEmitter.event().name(eventName).data(payload));
            } catch (IOException | IllegalStateException exception) {
                complete();
            }
        }

        private void complete() {
            if (completed.compareAndSet(false, true)) {
                emitter.complete();
            }
        }
    }
}
