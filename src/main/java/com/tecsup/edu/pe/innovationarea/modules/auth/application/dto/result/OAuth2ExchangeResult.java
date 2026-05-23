package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result;

public record OAuth2ExchangeResult(
        String code,
        String redirectUri
) {
}
