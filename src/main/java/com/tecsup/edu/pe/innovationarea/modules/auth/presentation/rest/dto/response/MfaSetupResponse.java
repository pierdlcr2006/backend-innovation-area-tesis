package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record MfaSetupResponse(
        @Schema(description = "Secreto TOTP en Base32. El frontend puede mostrarlo como fallback si el usuario no puede escanear el QR.", example = "JBSWY3DPEHPK3PXP")
        String secret,

        @Schema(description = "URI otpauth usada para generar el QR en el frontend.", example = "otpauth://totp/TECSUP%20Innovation:user@tecsup.edu.pe?secret=JBSWY3DPEHPK3PXP&issuer=TECSUP%20Innovation&algorithm=SHA1&digits=6&period=30")
        String otpauthUri
) {
}
