package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RegenerateMfaRecoveryCodesRequest(
        @Schema(description = "Codigo TOTP de 6 digitos requerido para regenerar recovery codes.", example = "123456")
        @NotBlank
        @Pattern(regexp = "\\d{6}", message = "MFA code must have 6 digits")
        String code
) {
}
