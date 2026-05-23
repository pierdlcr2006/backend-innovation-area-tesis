package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.external.google;

import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

@Component
public class GoogleOAuth2UserInfoAdapter {

    public GoogleUserInfo from(OAuth2User user) {
        return new GoogleUserInfo(
                user.getAttribute("sub"),
                user.getAttribute("email"),
                user.getAttribute("name"),
                user.getAttribute("picture")
        );
    }
}
