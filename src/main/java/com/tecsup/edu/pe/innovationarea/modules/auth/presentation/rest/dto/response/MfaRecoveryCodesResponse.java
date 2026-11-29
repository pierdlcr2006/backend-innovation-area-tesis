package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record MfaRecoveryCodesResponse(
        @Schema(description = "Codigos de recuperacion de un solo uso. Solo se muestran al activar MFA o al regenerarlos.", example = "[\"ABCD-EFGH-IJKL\", \"MNOP-QRST-UVWX\"]")
        List<String> recoveryCodes
) {
}
