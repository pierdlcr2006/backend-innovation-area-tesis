package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.controller.imports;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.imports.ConfirmUserImportCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.imports.ValidateUserImportCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.imports.ConfirmUserImportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.imports.DownloadUserImportTemplateUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.imports.GetUserImportBatchUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.imports.SearchUserImportRowsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.imports.ValidateUserImportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.imports.UserImportBatchResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.imports.UserImportRowResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.mapper.imports.UserImportRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/v1/users/imports")
@Tag(name = "Importacion Masiva De Usuarios", description = "Descarga de plantilla Excel, validacion y procesamiento asincrono de usuarios.")
public class UserImportController {

    private final DownloadUserImportTemplateUseCase downloadTemplateUseCase;
    private final ValidateUserImportUseCase validateUserImportUseCase;
    private final ConfirmUserImportUseCase confirmUserImportUseCase;
    private final GetUserImportBatchUseCase getUserImportBatchUseCase;
    private final SearchUserImportRowsUseCase searchUserImportRowsUseCase;

    public UserImportController(
            DownloadUserImportTemplateUseCase downloadTemplateUseCase,
            ValidateUserImportUseCase validateUserImportUseCase,
            ConfirmUserImportUseCase confirmUserImportUseCase,
            GetUserImportBatchUseCase getUserImportBatchUseCase,
            SearchUserImportRowsUseCase searchUserImportRowsUseCase
    ) {
        this.downloadTemplateUseCase = downloadTemplateUseCase;
        this.validateUserImportUseCase = validateUserImportUseCase;
        this.confirmUserImportUseCase = confirmUserImportUseCase;
        this.getUserImportBatchUseCase = getUserImportBatchUseCase;
        this.searchUserImportRowsUseCase = searchUserImportRowsUseCase;
    }

    @GetMapping("/template")
    @PreAuthorize("hasAuthority('USER_IMPORT_TEMPLATE')")
    @Operation(summary = "Descargar plantilla Excel para importacion de usuarios")
    public ResponseEntity<byte[]> downloadTemplate() {
        var template = downloadTemplateUseCase.downloadTemplate();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(template.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(template.fileName()).build().toString())
                .body(template.content());
    }

    @PostMapping(value = "/validate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('USER_IMPORT_VALIDATE')")
    @Operation(summary = "Validar archivo Excel de usuarios", description = "Valida estructura y filas del archivo. No crea usuarios.")
    public ResponseEntity<ApiResponse<UserImportBatchResponse>> validate(
            @Parameter(description = "Archivo .xlsx basado en la plantilla oficial.", required = true)
            @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        try {
            var result = validateUserImportUseCase.validate(new ValidateUserImportCommand(
                    file.getOriginalFilename(),
                    file.getContentType(),
                    file.getSize(),
                    file.getBytes(),
                    actor.id()
            ));
            return ResponseEntity.ok(ApiResponse.ok(UserImportRestMapper.toResponse(result)));
        } catch (IOException exception) {
            throw new BusinessException("USER_IMPORT_INVALID_FILE", "No se pudo leer el archivo enviado");
        }
    }

    @GetMapping("/{batchId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('USER_IMPORT_READ')")
    @Operation(summary = "Consultar resumen de importacion")
    public ResponseEntity<ApiResponse<UserImportBatchResponse>> getById(@PathVariable UUID batchId) {
        var result = getUserImportBatchUseCase.getById(batchId);
        return ResponseEntity.ok(ApiResponse.ok(UserImportRestMapper.toResponse(result)));
    }

    @GetMapping("/{batchId:[0-9a-fA-F\\-]{36}}/rows")
    @PreAuthorize("hasAuthority('USER_IMPORT_READ')")
    @Operation(summary = "Listar filas de una importacion con paginacion")
    public ResponseEntity<ApiResponse<PageResponse<UserImportRowResponse>>> rows(
            @PathVariable UUID batchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        var result = searchUserImportRowsUseCase.search(batchId, page, size);
        return ResponseEntity.ok(ApiResponse.ok(UserImportRestMapper.toResponse(result)));
    }

    @PostMapping("/{batchId:[0-9a-fA-F\\-]{36}}/confirm")
    @PreAuthorize("hasAuthority('USER_IMPORT_CONFIRM')")
    @Operation(summary = "Confirmar importacion validada", description = "Cambia el batch a PROCESSING y ejecuta la creacion de usuarios en segundo plano.")
    public ResponseEntity<ApiResponse<UserImportBatchResponse>> confirm(@PathVariable UUID batchId, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = confirmUserImportUseCase.confirm(new ConfirmUserImportCommand(batchId, actor.id()));
        return ResponseEntity.accepted().body(ApiResponse.ok(UserImportRestMapper.toResponse(result)));
    }
}
