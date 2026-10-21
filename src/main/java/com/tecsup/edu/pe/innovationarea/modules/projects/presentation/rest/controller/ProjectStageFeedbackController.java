package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddStageFeedbackCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UploadProjectDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AddStageFeedbackUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AddProjectCommentRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectCommentResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/stages/{stageId:[0-9a-fA-F\\-]{36}}/feedback")
@Tag(name = "Feedback por hito", description = "Comentarios del mentor vinculados a un hito y sus archivos de evidencia.")
public class ProjectStageFeedbackController {
    private final AddStageFeedbackUseCase feedback;

    public ProjectStageFeedbackController(AddStageFeedbackUseCase feedback) {
        this.feedback = feedback;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority('PROJECT_COMMENT_CREATE') and @projectAccess.isMentor(#projectId, authentication)")
    @Operation(summary = "Registrar feedback de un hito", description = "Solo un mentor activo puede registrar texto sobre un hito existente. Para adjuntar archivos, envíe multipart/form-data. La respuesta incluye stageId y attachments.")
    public ResponseEntity<ApiResponse<ProjectCommentResponse>> addText(@PathVariable UUID projectId,
            @PathVariable UUID stageId, @Valid @RequestBody AddProjectCommentRequest request,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        return created(new AddStageFeedbackCommand(projectId, stageId, actor.id(), request.content(), List.of()));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('PROJECT_COMMENT_CREATE') and @projectAccess.isMentor(#projectId, authentication)")
    @Operation(summary = "Registrar feedback de un hito con adjuntos", description = "Recibe content y hasta cinco archivos bajo la clave files. Cada archivo sigue la política de documentos del proyecto (PDF, PNG, JPEG, DOCX, XLSX o ZIP), con almacenamiento local o S3 según configuración.")
    public ResponseEntity<ApiResponse<ProjectCommentResponse>> addMultipart(@PathVariable UUID projectId,
            @PathVariable UUID stageId, @RequestParam String content,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        List<UploadProjectDocumentCommand> uploads = files == null ? List.of()
                : files.stream().map(file -> ProjectRestMapper.toCommand(projectId, file, "EVIDENCE", actor.id())).toList();
        return created(new AddStageFeedbackCommand(projectId, stageId, actor.id(), content, uploads));
    }

    private ResponseEntity<ApiResponse<ProjectCommentResponse>> created(AddStageFeedbackCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(ProjectRestMapper.toResponse(feedback.add(command))));
    }
}
