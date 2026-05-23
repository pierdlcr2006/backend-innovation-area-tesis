package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.ListPermissionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.PermissionResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/access")
@Tag(name = "Access Management", description = "RBAC roles and permissions endpoints.")
public class AccessController {

    private final ListPermissionsUseCase listPermissionsUseCase;

    public AccessController(ListPermissionsUseCase listPermissionsUseCase) {
        this.listPermissionsUseCase = listPermissionsUseCase;
    }

    @GetMapping("/permissions")
    @PreAuthorize("hasAuthority('ROLE_READ')")
    @Operation(summary = "List active permissions")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> permissions() {
        List<PermissionResponse> permissions = listPermissionsUseCase.listActivePermissions().stream()
                .map(permission -> new PermissionResponse(permission.code(), permission.module(), permission.description()))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(permissions));
    }
}
