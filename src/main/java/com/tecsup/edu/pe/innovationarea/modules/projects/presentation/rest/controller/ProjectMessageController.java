package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.ProjectMessageUpload;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ProjectMessagesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.service.ProjectDocumentPolicy;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.SendProjectMessageRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectMessagePageResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectMessageResponse;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/messages")
@Tag(name = "Mensajes del proyecto", description = "Conversación privada entre el mentor activo y los integrantes del proyecto o sus equipos vinculados.")
public class ProjectMessageController {
    private final ProjectMessagesUseCase messages;

    public ProjectMessageController(ProjectMessagesUseCase messages) {
        this.messages = messages;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canUseMessages(#projectId, authentication)")
    @Operation(summary = "Consultar mensajes del proyecto", description = "Sin afterId devuelve hasta los últimos limit mensajes en orden ascendente. Para polling envíe el nextCursor anterior como afterId y repita periódicamente; devuelve solo mensajes posteriores, sin pérdida por marcas de tiempo iguales. Solo el mentor activo y el equipo pueden leer.")
    public ResponseEntity<ApiResponse<ProjectMessagePageResponse>> list(@PathVariable UUID projectId,
            @RequestParam(required = false) UUID afterId, @RequestParam(defaultValue = "50") int limit,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        var content = messages.list(projectId, actor.id(), afterId, limit).stream()
                .map(ProjectMessageResponse::from).toList();
        UUID cursor = content.isEmpty() ? null : content.getLast().id();
        return ResponseEntity.ok(ApiResponse.ok(new ProjectMessagePageResponse(content, cursor)));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority('PROJECT_COMMENT_CREATE') and @projectAccess.canUseMessages(#projectId, authentication)")
    @Operation(summary = "Enviar mensaje de texto", description = "Guarda un mensaje de 1 a 4000 caracteres. Para adjuntar archivos use multipart/form-data en esta misma ruta. Solo pueden enviar el mentor activo y los integrantes del proyecto o de sus equipos.")
    public ResponseEntity<ApiResponse<ProjectMessageResponse>> sendText(@PathVariable UUID projectId,
            @Valid @RequestBody SendProjectMessageRequest request,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ProjectMessageResponse.from(
                messages.send(projectId, actor.id(), request.text(), List.of()))));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('PROJECT_COMMENT_CREATE') and @projectAccess.canUseMessages(#projectId, authentication)")
    @Operation(summary = "Enviar mensaje con adjuntos", description = "Envía text y hasta tres partes files. Admite PDF, PNG, JPEG, DOCX, XLSX o ZIP; cada archivo respeta también el límite multipart configurado. Se almacenan en la modalidad local o S3 vigente y solo se descargan por la ruta autorizada devuelta en attachments.downloadPath.")
    public ResponseEntity<ApiResponse<ProjectMessageResponse>> sendWithFiles(@PathVariable UUID projectId,
            @RequestPart("text") String text,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @AuthenticationPrincipal AuthenticatedUser actor) {
        var uploads = files == null ? List.<ProjectMessageUpload>of() : files.stream().map(this::upload).toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(ProjectMessageResponse.from(
                messages.send(projectId, actor.id(), text, uploads))));
    }

    @GetMapping("/{messageId:[0-9a-fA-F\\-]{36}}/attachments/{attachmentId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canUseMessages(#projectId, authentication)")
    @Operation(summary = "Descargar adjunto de mensaje", description = "Entrega el archivo solo si pertenece al mensaje y proyecto indicados y el usuario sigue siendo mentor o integrante activo del equipo. Nunca expone la clave interna de almacenamiento.")
    public ResponseEntity<byte[]> download(@PathVariable UUID projectId, @PathVariable UUID messageId,
            @PathVariable UUID attachmentId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var file = messages.download(projectId, actor.id(), messageId, attachmentId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.fileName(), StandardCharsets.UTF_8).build().toString())
                .body(file.content());
    }

    private ProjectMessageUpload upload(MultipartFile file) {
        ProjectDocumentPolicy.validate(file.getOriginalFilename(), file.getContentType(), file.getSize());
        try {
            return new ProjectMessageUpload(file.getOriginalFilename(), file.getContentType(), file.getBytes());
        } catch (IOException exception) {
            throw new BusinessException("PROJECT_MESSAGE_UPLOAD_ERROR", "No se pudo leer el adjunto del mensaje");
        }
    }
}
