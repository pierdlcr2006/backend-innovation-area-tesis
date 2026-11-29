package com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ChatSourceResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ChatStreamSink;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ListApplicationIntelligenceChatMessagesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ListApplicationIntelligenceChatSessionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.StartApplicationIntelligenceChatUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.StreamApplicationIntelligenceChatUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.request.StartApplicationChatSessionRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.request.StreamApplicationChatRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ChatMessageResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ChatSessionResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.dto.response.ChatStreamEventResponse;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.presentation.rest.mapper.ApplicationIntelligenceRestMapper;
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
@Tag(name = "Application Intelligence Chat", description = "RAG chat with streaming responses over indexed innovation application knowledge.")
public class ApplicationIntelligenceChatController {

    private final StartApplicationIntelligenceChatUseCase startChatSessionUseCase;
    private final ListApplicationIntelligenceChatSessionsUseCase listChatSessionsUseCase;
    private final ListApplicationIntelligenceChatMessagesUseCase listChatMessagesUseCase;
    private final StreamApplicationIntelligenceChatUseCase streamChatUseCase;

    public ApplicationIntelligenceChatController(StartApplicationIntelligenceChatUseCase startChatSessionUseCase, ListApplicationIntelligenceChatSessionsUseCase listChatSessionsUseCase, ListApplicationIntelligenceChatMessagesUseCase listChatMessagesUseCase, StreamApplicationIntelligenceChatUseCase streamChatUseCase) {
        this.startChatSessionUseCase = startChatSessionUseCase;
        this.listChatSessionsUseCase = listChatSessionsUseCase;
        this.listChatMessagesUseCase = listChatMessagesUseCase;
        this.streamChatUseCase = streamChatUseCase;
    }

    @PostMapping("/sessions")
    @PreAuthorize("hasAuthority('AI_APPLICATION_CHAT')")
    @Operation(summary = "Create application intelligence chat session")
    public ResponseEntity<ApiResponse<ChatSessionResponse>> start(@Valid @RequestBody(required = false) StartApplicationChatSessionRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = startChatSessionUseCase.start(ApplicationIntelligenceRestMapper.toCommand(request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ApplicationIntelligenceRestMapper.toResponse(result)));
    }

    @GetMapping("/sessions")
    @PreAuthorize("hasAuthority('AI_APPLICATION_CHAT')")
    @Operation(summary = "List own application intelligence chat sessions")
    public ResponseEntity<ApiResponse<List<ChatSessionResponse>>> listSessions(@AuthenticationPrincipal AuthenticatedUser actor) {
        var result = listChatSessionsUseCase.list(actor.id()).stream()
                .map(ApplicationIntelligenceRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/sessions/{sessionId:[0-9a-fA-F\\-]{36}}/messages")
    @PreAuthorize("hasAuthority('AI_APPLICATION_CHAT')")
    @Operation(summary = "List chat session messages")
    public ResponseEntity<ApiResponse<List<ChatMessageResponse>>> listMessages(@PathVariable UUID sessionId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = listChatMessagesUseCase.list(sessionId, actor.id()).stream()
                .map(ApplicationIntelligenceRestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PostMapping(value = "/sessions/{sessionId:[0-9a-fA-F\\-]{36}}/messages/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasAuthority('AI_APPLICATION_CHAT')")
    @Operation(summary = "Stream RAG answer for an application intelligence question")
    public SseEmitter stream(@PathVariable UUID sessionId, @Valid @RequestBody StreamApplicationChatRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        SseEmitter emitter = new SseEmitter(0L);
        streamChatUseCase.stream(ApplicationIntelligenceRestMapper.toCommand(sessionId, request, actor.id()), new SseChatStreamSink(emitter));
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
            send("sources", ChatStreamEventResponse.sources(sources.stream().map(ApplicationIntelligenceRestMapper::toResponse).toList()));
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
