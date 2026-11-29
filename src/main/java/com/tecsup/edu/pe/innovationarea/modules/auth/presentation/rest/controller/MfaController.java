package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.DisableMfaCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.RegenerateMfaRecoveryCodesCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.SetupMfaCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.VerifyMfaChallengeCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.VerifyMfaSetupCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.DisableMfaUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.GetMfaStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.RegenerateMfaRecoveryCodesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.SetupMfaUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.VerifyMfaChallengeUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.VerifyMfaSetupUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.principal.AuthenticatedUser;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.DisableMfaRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.RegenerateMfaRecoveryCodesRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.VerifyMfaChallengeRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request.VerifyMfaSetupRequest;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.AuthResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.MfaRecoveryCodesResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.MfaSetupResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response.MfaStatusResponse;
import com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.mapper.AuthRestMapper;
import com.tecsup.edu.pe.innovationarea.shared.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth/mfa")
@Tag(name = "Autenticacion MFA", description = "Autenticacion multifactor TOTP para usuarios locales creados en el sistema.")
public class MfaController {

    private final SetupMfaUseCase setupMfaUseCase;
    private final VerifyMfaSetupUseCase verifyMfaSetupUseCase;
    private final VerifyMfaChallengeUseCase verifyMfaChallengeUseCase;
    private final GetMfaStatusUseCase getMfaStatusUseCase;
    private final DisableMfaUseCase disableMfaUseCase;
    private final RegenerateMfaRecoveryCodesUseCase regenerateRecoveryCodesUseCase;

    public MfaController(
            SetupMfaUseCase setupMfaUseCase,
            VerifyMfaSetupUseCase verifyMfaSetupUseCase,
            VerifyMfaChallengeUseCase verifyMfaChallengeUseCase,
            GetMfaStatusUseCase getMfaStatusUseCase,
            DisableMfaUseCase disableMfaUseCase,
            RegenerateMfaRecoveryCodesUseCase regenerateRecoveryCodesUseCase
    ) {
        this.setupMfaUseCase = setupMfaUseCase;
        this.verifyMfaSetupUseCase = verifyMfaSetupUseCase;
        this.verifyMfaChallengeUseCase = verifyMfaChallengeUseCase;
        this.getMfaStatusUseCase = getMfaStatusUseCase;
        this.disableMfaUseCase = disableMfaUseCase;
        this.regenerateRecoveryCodesUseCase = regenerateRecoveryCodesUseCase;
    }

    @GetMapping("/status")
    @Operation(
            summary = "Consultar estado MFA del usuario autenticado",
            description = "Indica si el usuario tiene MFA activo, que metodo usa, cuando fue verificado y si por politica institucional deberia usar MFA."
    )
    public ResponseEntity<ApiResponse<MfaStatusResponse>> status(@AuthenticationPrincipal AuthenticatedUser user) {
        var result = getMfaStatusUseCase.getStatus(user.id());
        return ResponseEntity.ok(ApiResponse.ok(new MfaStatusResponse(result.enabled(), result.method(), result.verifiedAt(), result.required())));
    }

    @PostMapping("/setup")
    @Operation(
            summary = "Iniciar configuracion MFA TOTP",
            description = "Genera un secreto TOTP y una URI otpauth para que el frontend renderice un codigo QR compatible con Google Authenticator, Microsoft Authenticator, 1Password u otras apps TOTP."
    )
    public ResponseEntity<ApiResponse<MfaSetupResponse>> setup(@AuthenticationPrincipal AuthenticatedUser user) {
        var result = setupMfaUseCase.setup(new SetupMfaCommand(user.id()));
        return ResponseEntity.ok(ApiResponse.ok(new MfaSetupResponse(result.secret(), result.otpauthUri())));
    }

    @PostMapping("/setup/verify")
    @Operation(
            summary = "Verificar configuracion MFA y activar MFA",
            description = "Valida el codigo de 6 digitos generado por la app autenticadora. Si es correcto, activa MFA y devuelve codigos de recuperacion que solo deben mostrarse una vez."
    )
    public ResponseEntity<ApiResponse<MfaRecoveryCodesResponse>> verifySetup(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody VerifyMfaSetupRequest request
    ) {
        var result = verifyMfaSetupUseCase.verify(new VerifyMfaSetupCommand(user.id(), request.code()));
        return ResponseEntity.ok(ApiResponse.ok(new MfaRecoveryCodesResponse(result.recoveryCodes())));
    }

    @PostMapping("/challenge/verify")
    @Operation(
            summary = "Verificar challenge MFA y emitir JWT",
            description = "Segundo paso del login local cuando /v1/auth/login responde mfaRequired=true. Recibe el mfaChallengeId y un codigo TOTP o recovery code; si es valido, emite access token y refresh token."
    )
    public ResponseEntity<ApiResponse<AuthResponse>> verifyChallenge(
            @Valid @RequestBody VerifyMfaChallengeRequest request,
            HttpServletRequest servletRequest
    ) {
        var result = verifyMfaChallengeUseCase.verify(new VerifyMfaChallengeCommand(
                request.challengeId(),
                request.code(),
                clientIp(servletRequest),
                servletRequest.getHeader("User-Agent")
        ));
        return ResponseEntity.ok(ApiResponse.ok(AuthRestMapper.toResponse(result)));
    }

    @PostMapping("/disable")
    @Operation(
            summary = "Desactivar MFA del usuario autenticado",
            description = "Desactiva MFA luego de validar un codigo TOTP vigente. Tambien invalida los recovery codes existentes."
    )
    public ResponseEntity<Void> disable(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody DisableMfaRequest request
    ) {
        disableMfaUseCase.disable(new DisableMfaCommand(user.id(), request.code()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/recovery-codes/regenerate")
    @Operation(
            summary = "Regenerar codigos de recuperacion MFA",
            description = "Genera un nuevo set de recovery codes luego de validar un codigo TOTP. Los codigos anteriores quedan reemplazados."
    )
    public ResponseEntity<ApiResponse<MfaRecoveryCodesResponse>> regenerateRecoveryCodes(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody RegenerateMfaRecoveryCodesRequest request
    ) {
        var result = regenerateRecoveryCodesUseCase.regenerate(new RegenerateMfaRecoveryCodesCommand(user.id(), request.code()));
        return ResponseEntity.ok(ApiResponse.ok(new MfaRecoveryCodesResponse(result.recoveryCodes())));
    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
