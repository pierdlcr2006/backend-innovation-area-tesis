package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProgressBoardsRepository.Activity;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase.ProgressBoardsService;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase.ProgressBoardsService.Workspace;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.nio.charset.StandardCharsets;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;

@RestController
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/progress-boards")
@PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canUseMessages(#projectId, authentication)")
public class ProgressBoardsController {
    private final ProgressBoardsService service;

    public ProgressBoardsController(ProgressBoardsService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Consultar los tableros compartidos del proyecto")
    public ApiResponse<Workspace> load(@PathVariable UUID projectId) {
        return ApiResponse.ok(service.load(projectId));
    }

    @PutMapping
    @Operation(summary = "Guardar tableros por revisión", description = "Devuelve 409 cuando el equipo ya guardó una revisión más reciente.")
    public ResponseEntity<ApiResponse<Workspace>> save(@PathVariable UUID projectId, @RequestBody Workspace workspace,
                                       @AuthenticationPrincipal AuthenticatedUser actor) {
        if (workspace.revision() < 0 || workspace.boards() == null || !workspace.boards().isArray()
                || workspace.boards().toString().length() > 1_000_000 || !validBoards(workspace.boards())) {
            return ResponseEntity.badRequest().build();
        }
        return service.save(projectId, actor.id(), workspace)
                .map(saved -> ResponseEntity.ok(ApiResponse.ok(saved)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).build());
    }

    private static boolean validBoards(JsonNode boards) {
        for (JsonNode board : boards) {
            if (!named(board) || !board.path("lists").isArray()) return false;
            for (JsonNode list : board.path("lists")) {
                if (!named(list) || !list.path("cards").isArray()) return false;
                for (JsonNode card : list.path("cards")) {
                    if (!named(card) || !card.path("members").isArray() || !card.path("labels").isArray()
                            || !card.path("attachments").isArray() || !card.path("comments").isArray()
                            || !card.path("checklists").isArray()) return false;
                    for (JsonNode checklist : card.path("checklists")) {
                        if (!named(checklist) || !checklist.path("items").isArray()) return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean named(JsonNode item) {
        return item.path("id").isTextual() && !item.path("id").asText().isBlank()
                && item.path("title").isTextual() && !item.path("title").asText().isBlank();
    }

    @GetMapping("/activity")
    @Operation(summary = "Consultar las últimas revisiones de una tarea")
    public ApiResponse<List<Activity>> activity(@PathVariable UUID projectId, @RequestParam String taskId) {
        return ApiResponse.ok(service.activity(projectId, taskId));
    }

    @GetMapping("/attachments/{documentId}")
    @Operation(summary = "Descargar un adjunto del proyecto")
    public ResponseEntity<byte[]> download(@PathVariable UUID projectId, @PathVariable UUID documentId) {
        var file = service.download(projectId, documentId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.name(), StandardCharsets.UTF_8).build().toString())
                .body(file.content());
    }
}
