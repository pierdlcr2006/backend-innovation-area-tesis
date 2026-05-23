package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.AuthResult;

public interface OAuth2ExchangeUseCase {

    AuthResult exchange(String code);
}
