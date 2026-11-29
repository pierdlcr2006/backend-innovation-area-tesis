package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AddProjectDocumentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.GetProjectUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.RemoveProjectDocumentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.UploadProjectDocumentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request.AddProjectDocumentRequest;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectDocumentResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response.ProjectResponse;
import com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.mapper.ProjectRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId:[0-9a-fA-F\\-]{36}}/documents")
@Tag(name = "Documentos de proyectos", description = "Consulta, carga y eliminación de archivos y evidencias; un entregable evaluable se gestiona por separado.")
public class ProjectDocumentController {

    private final GetProjectUseCase getProjectUseCase;
    private final AddProjectDocumentUseCase addProjectDocumentUseCase;
    private final UploadProjectDocumentUseCase uploadProjectDocumentUseCase;
    private final RemoveProjectDocumentUseCase removeProjectDocumentUseCase;

    public ProjectDocumentController(GetProjectUseCase getProjectUseCase, AddProjectDocumentUseCase addProjectDocumentUseCase, UploadProjectDocumentUseCase uploadProjectDocumentUseCase, RemoveProjectDocumentUseCase removeProjectDocumentUseCase) {
        this.getProjectUseCase = getProjectUseCase;
        this.addProjectDocumentUseCase = addProjectDocumentUseCase;
        this.uploadProjectDocumentUseCase = uploadProjectDocumentUseCase;
        this.removeProjectDocumentUseCase = removeProjectDocumentUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PROJECT_READ') and @projectAccess.canViewProject(#projectId, authentication)")
    @Operation(summary = "Listar documentos", description = "Devuelve los metadatos de los archivos registrados en el proyecto, incluido feedbackId si son adjuntos de mentoría.")
    public ResponseEntity<ApiResponse<List<ProjectDocumentResponse>>> list(@PathVariable UUID projectId) {
        ProjectResponse project = ProjectRestMapper.toResponse(getProjectUseCase.getById(projectId));
        return ResponseEntity.ok(ApiResponse.ok(project.documents()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PROJECT_DOCUMENT_MANAGE') and !hasRole('TEACHER') and @projectAccess.canEdit(#projectId, authentication)")
    @Operation(summary = "Registrar metadatos de documento", description = "Registra la referencia a un documento previamente alojado; para cargar un archivo nuevo use /upload.")
    public ResponseEntity<ApiResponse<ProjectResponse>> add(@PathVariable UUID projectId, @Valid @RequestBody AddProjectDocumentRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = addProjectDocumentUseCase.addDocument(ProjectRestMapper.toCommand(projectId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('PROJECT_DOCUMENT_MANAGE') and !hasRole('TEACHER') and @projectAccess.canEdit(#projectId, authentication)")
    @Operation(summary = "Subir documento", description = "Carga un archivo en el almacenamiento configurado (local o S3) y registra sus metadatos. Se admiten PDF, PNG, JPEG, WebP, DOCX, XLSX, CSV, TXT, PPTX y ZIP, con los límites de tamaño del servidor.")
    public ResponseEntity<ApiResponse<ProjectResponse>> upload(
            @PathVariable UUID projectId,
            @RequestPart("file") MultipartFile file,
            @RequestParam(required = false) String documentType,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        var result = uploadProjectDocumentUseCase.uploadDocument(ProjectRestMapper.toCommand(projectId, file, documentType, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }

    @DeleteMapping("/{documentId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('PROJECT_DOCUMENT_MANAGE') and !hasRole('TEACHER') and @projectAccess.canEdit(#projectId, authentication)")
    @Operation(summary = "Eliminar documento", description = "Quita el documento del proyecto y solicita su eliminación en el almacenamiento configurado.")
    public ResponseEntity<ApiResponse<ProjectResponse>> remove(@PathVariable UUID projectId, @PathVariable UUID documentId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = removeProjectDocumentUseCase.removeDocument(ProjectRestMapper.toRemoveDocumentCommand(projectId, documentId, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(ProjectRestMapper.toResponse(result)));
    }
}
