package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase.ProjectCertificatesService;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectCertificate;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/me/certificates")
@PreAuthorize("isAuthenticated()")
public class ProjectCertificateController {
    private final ProjectCertificatesService certificates;

    public ProjectCertificateController(ProjectCertificatesService certificates) {
        this.certificates = certificates;
    }

    @GetMapping
    @Operation(summary = "Lista los certificados del usuario autenticado")
    public ApiResponse<List<ProjectCertificate>> list(@AuthenticationPrincipal AuthenticatedUser actor) {
        return ApiResponse.ok(certificates.list(actor.id()));
    }

    @GetMapping("/{id}/pdf")
    @Operation(summary = "Descarga un certificado propio en PDF", description = "Devuelve 404 si el certificado no existe o pertenece a otra cuenta.")
    public ResponseEntity<byte[]> download(@AuthenticationPrincipal AuthenticatedUser actor, @PathVariable UUID id) throws IOException {
        return attachment(certificates.download(actor.id(), id), MediaType.APPLICATION_PDF);
    }

    @GetMapping("/zip")
    @Operation(summary = "Descarga los certificados propios en un ZIP")
    public ResponseEntity<byte[]> downloadAll(@AuthenticationPrincipal AuthenticatedUser actor) throws IOException {
        return attachment(certificates.downloadAll(actor.id()), MediaType.parseMediaType("application/zip"));
    }

    private ResponseEntity<byte[]> attachment(ProjectCertificatesService.Download download, MediaType type) {
        return ResponseEntity.ok().contentType(type).cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(download.filename()).build().toString())
                .body(download.bytes());
    }
}
