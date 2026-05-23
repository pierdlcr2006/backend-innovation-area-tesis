package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.OAuth2ExchangeResult;

public interface GoogleOAuth2LoginUseCase {

    OAuth2ExchangeResult handleGoogleLogin(String email, String fullName, String googleId, String pictureUrl, String ipAddress, String userAgent);
}
