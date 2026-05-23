package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.oauth2;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.config.AuthApplicationProperties;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class OAuth2AuthenticationFailureHandler implements AuthenticationFailureHandler {

    private final AuthApplicationProperties properties;

    public OAuth2AuthenticationFailureHandler(AuthApplicationProperties properties) {
        this.properties = properties;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
        String redirectUri = properties.oauth2().failureRedirectUri()
                + "?error=" + URLEncoder.encode("oauth2_login_failed", StandardCharsets.UTF_8);
        response.sendRedirect(redirectUri);
    }
}
