package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.oauth2;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.config.AuthApplicationProperties;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.OAuth2ExchangeResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.GoogleOAuth2LoginUseCase;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final GoogleOAuth2LoginUseCase googleOAuth2LoginUseCase;
    private final AuthApplicationProperties properties;

    public OAuth2AuthenticationSuccessHandler(GoogleOAuth2LoginUseCase googleOAuth2LoginUseCase, AuthApplicationProperties properties) {
        this.googleOAuth2LoginUseCase = googleOAuth2LoginUseCase;
        this.properties = properties;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        try {
            OAuth2ExchangeResult result = googleOAuth2LoginUseCase.handleGoogleLogin(
                    oauth2User.getAttribute("email"),
                    oauth2User.getAttribute("name"),
                    oauth2User.getAttribute("sub"),
                    oauth2User.getAttribute("picture"),
                    clientIp(request),
                    request.getHeader("User-Agent")
            );
            response.sendRedirect(result.redirectUri());
        } catch (RuntimeException exception) {
            String redirectUri = properties.oauth2().failureRedirectUri()
                    + "?error=" + URLEncoder.encode("oauth2_login_denied", StandardCharsets.UTF_8);
            response.sendRedirect(redirectUri);
        }
    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
