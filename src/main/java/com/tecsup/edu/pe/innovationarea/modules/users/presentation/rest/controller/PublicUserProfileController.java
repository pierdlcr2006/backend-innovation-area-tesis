package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.GetPublicUserProfileUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.PublicUserProfileResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/users")
@Tag(name = "Perfil público de participantes", description = "Consulta segura de los datos visibles de otros participantes.")
@SecurityRequirement(name = "bearerAuth")
public class PublicUserProfileController {

    private final GetPublicUserProfileUseCase profiles;

    public PublicUserProfileController(GetPublicUserProfileUseCase profiles) {
        this.profiles = profiles;
    }

    @GetMapping("/{userId:[0-9a-fA-F\\-]{36}}/profile")
    @Operation(summary = "Ver perfil de otro participante", description = "Solo muestra usuarios activos y campos de presentación: nombre, foto, sede, carrera, área y tipo. No expone DNI, correos, teléfono, proveedor, roles ni permisos. Requiere autenticación.")
    public ResponseEntity<ApiResponse<PublicUserProfileResponse>> get(@PathVariable UUID userId) {
        var result = profiles.getProfile(userId);
        return ResponseEntity.ok(ApiResponse.ok(new PublicUserProfileResponse(result.id(), result.firstName(),
                result.lastName(), result.fullName(), result.photoUrl(), result.campusCode(), result.careerCode(),
                result.areaCode(), result.userType())));
    }
}
