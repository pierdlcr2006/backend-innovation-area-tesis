package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.GetUserProfileUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.UpdateUserProfileUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request.UpdateMyProfileRequest;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.UserProfileResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.mapper.UserRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.exception.ApiErrorResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/users/me/profile")
@Tag(name = "Perfil del participante", description = "Consulta y actualización segura del perfil del usuario autenticado.")
@SecurityRequirement(name = "bearerAuth")
public class UserProfileController {

    private final GetUserProfileUseCase getUserProfileUseCase;
    private final UpdateUserProfileUseCase updateUserProfileUseCase;

    public UserProfileController(GetUserProfileUseCase getUserProfileUseCase, UpdateUserProfileUseCase updateUserProfileUseCase) {
        this.getUserProfileUseCase = getUserProfileUseCase;
        this.updateUserProfileUseCase = updateUserProfileUseCase;
    }

    @GetMapping
    @Operation(
            summary = "Consultar mi perfil",
            description = "Devuelve los datos personales e institucionales del participante autenticado, sus roles activos, permisos efectivos y fechas relevantes de la cuenta. Los datos se obtienen exclusivamente del usuario identificado por el JWT."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Perfil encontrado."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "JWT ausente, inválido o expirado.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "El usuario autenticado ya no existe en gestión de usuarios.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<ApiResponse<UserProfileResponse>> profile(@AuthenticationPrincipal AuthenticatedUser user) {
        var result = getUserProfileUseCase.getProfile(user.id());
        return ResponseEntity.ok(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }

    @PutMapping
    @Operation(
            summary = "Editar mi perfil",
            description = "Actualiza únicamente nombres, apellidos, correo personal, celular y fotografía del participante autenticado. El correo institucional, DNI, sede, carrera, área, tipo de usuario, estado, proveedor y roles son datos institucionales protegidos y no se aceptan en este endpoint."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            description = "Datos personales editables. Los valores opcionales pueden enviarse como null o cadena vacía para eliminarlos.",
            content = @Content(
                    schema = @Schema(implementation = UpdateMyProfileRequest.class),
                    examples = @ExampleObject(
                            name = "Perfil actualizado",
                            value = """
                                    {
                                      "firstName": "Piero",
                                      "lastName": "De la Cruz",
                                      "personalEmail": "piero.personal@gmail.com",
                                      "phone": "987654321",
                                      "photoUrl": "https://cdn.tecsup.edu.pe/perfiles/piero.jpg"
                                    }
                                    """
                    )
            )
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Perfil actualizado correctamente."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Uno o más campos no cumplen las reglas de validación.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "JWT ausente, inválido o expirado.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "El usuario autenticado ya no existe en gestión de usuarios.", content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(@Valid @RequestBody UpdateMyProfileRequest request, @AuthenticationPrincipal AuthenticatedUser user) {
        var result = updateUserProfileUseCase.updateProfile(UserRestMapper.toCommand(user.id(), request));
        return ResponseEntity.ok(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }
}
