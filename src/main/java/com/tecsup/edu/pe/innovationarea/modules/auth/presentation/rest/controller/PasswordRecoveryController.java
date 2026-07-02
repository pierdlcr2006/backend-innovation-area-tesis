package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.RequestPasswordResetCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.ResetPasswordCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.RequestPasswordResetUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.ResetPasswordUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.ForgotPasswordRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.ResetPasswordRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.MessageResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth/password")
@Tag(name = "Recuperacion de Contrasena", description = "Solicitud, activacion y confirmacion de contrasena para usuarios locales.")
public class PasswordRecoveryController {

    private final RequestPasswordResetUseCase requestPasswordResetUseCase;
    private final ResetPasswordUseCase resetPasswordUseCase;

    public PasswordRecoveryController(
            RequestPasswordResetUseCase requestPasswordResetUseCase,
            ResetPasswordUseCase resetPasswordUseCase
    ) {
        this.requestPasswordResetUseCase = requestPasswordResetUseCase;
        this.resetPasswordUseCase = resetPasswordUseCase;
    }

    @PostMapping("/forgot")
    @Operation(
            summary = "Solicitar recuperacion de contrasena",
            description = "Genera un token de un solo uso y envia un correo si el usuario local existe. Tambien reenvia activacion para usuarios locales pendientes sin contrasena. La respuesta siempre es generica para evitar enumeracion de usuarios."
    )
    public ResponseEntity<ApiResponse<MessageResponse>> forgot(@Valid @RequestBody ForgotPasswordRequest request, HttpServletRequest servletRequest) {
        var result = requestPasswordResetUseCase.requestReset(new RequestPasswordResetCommand(
                request.email(),
                clientIp(servletRequest),
                servletRequest.getHeader("User-Agent")
        ));
        return ResponseEntity.ok(ApiResponse.ok(new MessageResponse(result.message())));
    }

    @PostMapping("/reset")
    @Operation(
            summary = "Cambiar contrasena con token de recuperacion",
            description = "Valida el token recibido por correo. Si el usuario local estaba pendiente, crea su primera contrasena y activa la cuenta; si ya estaba activo, cambia la contrasena y revoca sesiones activas."
    )
    public ResponseEntity<ApiResponse<MessageResponse>> reset(@Valid @RequestBody ResetPasswordRequest request) {
        var result = resetPasswordUseCase.reset(new ResetPasswordCommand(request.token(), request.newPassword()));
        return ResponseEntity.ok(ApiResponse.ok(new MessageResponse(result.message())));
    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
