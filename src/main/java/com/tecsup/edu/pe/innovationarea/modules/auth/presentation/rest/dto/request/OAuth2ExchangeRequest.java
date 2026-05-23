package com.tecsup.edu.pe.innovationarea.modules.auth.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

public record OAuth2ExchangeRequest(
        @NotBlank
        String code
) {
}
