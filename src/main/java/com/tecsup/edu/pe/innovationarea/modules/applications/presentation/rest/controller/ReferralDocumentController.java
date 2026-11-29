package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.ReferralDocumentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/v1/applications/referrals/{referralId}/documents/{documentId}")
@PreAuthorize("hasRole('TEACHER') and hasAuthority('APPLICATION_READ_OWN')")
public class ReferralDocumentController {
    private final ReferralDocumentUseCase documents;

    public ReferralDocumentController(ReferralDocumentUseCase documents) {
        this.documents = documents;
    }

    @GetMapping
    @Operation(summary = "Descargar un adjunto de mi referido")
    public ResponseEntity<byte[]> download(@PathVariable UUID referralId, @PathVariable UUID documentId,
                                           @AuthenticationPrincipal AuthenticatedUser actor) {
        var file = documents.download(actor.id(), referralId, documentId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.name(), StandardCharsets.UTF_8).build().toString())
                .body(file.content());
    }

    @PostMapping("/ai-review")
    @Operation(summary = "Analizar el texto de un adjunto propio con IA sin modificar su evaluación oficial")
    public ApiResponse<ReferralDocumentUseCase.Review> review(@PathVariable UUID referralId, @PathVariable UUID documentId,
                                                              @AuthenticationPrincipal AuthenticatedUser actor) {
        return ApiResponse.ok(documents.review(actor.id(), referralId, documentId));
    }
}
