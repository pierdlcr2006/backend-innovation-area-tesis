package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.SearchApplicationMemberCandidatesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response.ApplicationMemberCandidateResponse;
import com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.mapper.ApplicationRestMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/event-editions/{editionId:[0-9a-fA-F\\-]{36}}/applications/member-candidates")
@Tag(name = "Project Applications", description = "Institutional project applications and proposal review workflow.")
public class ApplicationMemberCandidateController {

    private final SearchApplicationMemberCandidatesUseCase searchApplicationMemberCandidatesUseCase;

    public ApplicationMemberCandidateController(SearchApplicationMemberCandidatesUseCase searchApplicationMemberCandidatesUseCase) {
        this.searchApplicationMemberCandidatesUseCase = searchApplicationMemberCandidatesUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('APPLICATION_CREATE')")
    @Operation(summary = "Search eligible student users to add as application members")
    public ResponseEntity<ApiResponse<PageResponse<ApplicationMemberCandidateResponse>>> search(
            @PathVariable UUID editionId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String campusCode,
            @RequestParam(required = false) String careerCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "fullName,asc") String sort,
            @AuthenticationPrincipal AuthenticatedUser actor
    ) {
        var result = searchApplicationMemberCandidatesUseCase.search(
                ApplicationRestMapper.toMemberCandidateQuery(editionId, actor.id(), q, campusCode, careerCode, page, size, sort)
        );
        return ResponseEntity.ok(ApiResponse.ok(ApplicationRestMapper.toMemberCandidatePageResponse(result)));
    }
}
