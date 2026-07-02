package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.ChangeUserStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.CreateUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.GetUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.SearchUsersUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.UpdateUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request.ChangeUserStatusRequest;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request.CreateUserRequest;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.request.UpdateUserRequest;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.UserResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.UserSummaryResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.mapper.UserRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/users")
@Tag(name = "Gestion de Usuarios", description = "Administracion institucional de usuarios, busqueda, estado, perfil y clasificacion de autenticacion.")
public class UserManagementController {

    private final CreateUserUseCase createUserUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final GetUserUseCase getUserUseCase;
    private final SearchUsersUseCase searchUsersUseCase;
    private final ChangeUserStatusUseCase changeUserStatusUseCase;

    public UserManagementController(CreateUserUseCase createUserUseCase, UpdateUserUseCase updateUserUseCase, GetUserUseCase getUserUseCase, SearchUsersUseCase searchUsersUseCase, ChangeUserStatusUseCase changeUserStatusUseCase) {
        this.createUserUseCase = createUserUseCase;
        this.updateUserUseCase = updateUserUseCase;
        this.getUserUseCase = getUserUseCase;
        this.searchUsersUseCase = searchUsersUseCase;
        this.changeUserStatusUseCase = changeUserStatusUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('USER_READ')")
    @Operation(summary = "Buscar usuarios con paginacion")
    public ResponseEntity<ApiResponse<PageResponse<UserSummaryResponse>>> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String campusCode,
            @RequestParam(required = false) String careerCode,
            @RequestParam(required = false) String areaCode,
            @RequestParam(required = false) String roleCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "lastName,asc") String sort
    ) {
        var result = searchUsersUseCase.search(UserRestMapper.toQuery(search, userType, status, campusCode, careerCode, areaCode, roleCode, page, size, sort));
        return ResponseEntity.ok(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('USER_CREATE')")
    @Operation(
            summary = "Crear usuario",
            description = """
                    Crea el perfil del usuario y clasifica automaticamente su acceso segun el dominio del correo principal.

                    Forma 1 - Usuario Google institucional:
                    Si `institutionalEmail` pertenece a un dominio configurado en `AUTH_ALLOWED_EMAIL_DOMAINS`, el usuario se crea con `provider = GOOGLE`, no tiene contrasena local y puede ingresar por Google OAuth2.

                    Forma 2 - Usuario local externo:
                    Si `institutionalEmail` no pertenece a un dominio permitido, el usuario se crea con `provider = LOCAL`, `status = PENDING`, sin contrasena inicial, y el backend envia un correo de activacion para que cree su contrasena.

                    Importante:
                    - El request no debe enviar password.
                    - El campo `provider` se mantiene solo por compatibilidad; el backend lo ignora y deriva el proveedor por dominio.
                    - Para usuarios LOCAL, el backend fuerza `status = PENDING` aunque el request envie `ACTIVE`.
                    - Para usuarios GOOGLE, el backend respeta `status` si se envia; si no se envia, usa `ACTIVE`.
                    """
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(examples = {
                    @ExampleObject(
                            name = "Usuario Google institucional",
                            summary = "Correo con dominio permitido",
                            description = "El backend lo crea como GOOGLE/ACTIVE y sin contrasena local.",
                            value = """
                                    {
                                      "firstName": "Juan",
                                      "lastName": "Perez",
                                      "institutionalEmail": "juan.perez@tecsup.edu.pe",
                                      "personalEmail": "juan.personal@gmail.com",
                                      "dni": "12345678",
                                      "phone": "987654321",
                                      "photoUrl": "https://cdn.tecsup.edu.pe/users/juan.png",
                                      "campusCode": "LIMA",
                                      "careerCode": "SOFTWARE",
                                      "areaCode": "INNOVATION",
                                      "userType": "STUDENT",
                                      "status": "ACTIVE",
                                      "provider": "GOOGLE"
                                    }
                                    """
                    ),
                    @ExampleObject(
                            name = "Usuario local externo",
                            summary = "Correo con dominio no permitido",
                            description = "El backend ignora provider/status del request, lo crea como LOCAL/PENDING y envia correo de activacion.",
                            value = """
                                    {
                                      "firstName": "Maria",
                                      "lastName": "Lopez",
                                      "institutionalEmail": "maria.lopez@example.com",
                                      "personalEmail": "maria.lopez@gmail.com",
                                      "dni": "87654321",
                                      "phone": "912345678",
                                      "photoUrl": null,
                                      "campusCode": "LIMA",
                                      "careerCode": "SOFTWARE",
                                      "areaCode": "INNOVATION",
                                      "userType": "STAFF",
                                      "status": "ACTIVE",
                                      "provider": "GOOGLE"
                                    }
                                    """
                    )
            })
    )
    public ResponseEntity<ApiResponse<UserResponse>> create(@Valid @org.springframework.web.bind.annotation.RequestBody CreateUserRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = createUserUseCase.create(UserRestMapper.toCommand(request, actor.id()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }

    @GetMapping("/{userId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('USER_READ')")
    @Operation(summary = "Obtener usuario por id")
    public ResponseEntity<ApiResponse<UserResponse>> getById(@PathVariable UUID userId) {
        var result = getUserUseCase.getById(userId);
        return ResponseEntity.ok(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }

    @PutMapping("/{userId:[0-9a-fA-F\\-]{36}}")
    @PreAuthorize("hasAuthority('USER_UPDATE')")
    @Operation(summary = "Actualizar usuario institucional")
    public ResponseEntity<ApiResponse<UserResponse>> update(@PathVariable UUID userId, @Valid @RequestBody UpdateUserRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = updateUserUseCase.update(UserRestMapper.toCommand(userId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }

    @PatchMapping("/{userId:[0-9a-fA-F\\-]{36}}/status")
    @PreAuthorize("hasAnyAuthority('USER_UPDATE','USER_DISABLE')")
    @Operation(
            summary = "Cambiar estado del usuario",
            description = "Cambia el estado institucional del usuario. Estados permitidos: ACTIVE, INACTIVE y DISABLED. PENDING esta reservado para activacion inicial de usuarios LOCAL creados sin contrasena y no se asigna manualmente. No permite activar usuarios LOCAL/PENDING que todavia no han creado contrasena; deben completar el enlace de activacion. Si el nuevo estado no es ACTIVE, se revocan refresh tokens y sesiones Redis activas para cortar el acceso inmediatamente."
    )
    public ResponseEntity<ApiResponse<UserResponse>> changeStatus(@PathVariable UUID userId, @Valid @RequestBody ChangeUserStatusRequest request, @AuthenticationPrincipal AuthenticatedUser actor) {
        var result = changeUserStatusUseCase.changeStatus(UserRestMapper.toCommand(userId, request, actor.id()));
        return ResponseEntity.ok(ApiResponse.ok(UserRestMapper.toResponse(result)));
    }
}
