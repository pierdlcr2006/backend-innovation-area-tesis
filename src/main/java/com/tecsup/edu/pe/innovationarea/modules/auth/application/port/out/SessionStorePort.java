package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.UserSession;

import java.util.Optional;

public interface SessionStorePort {

    void store(UserSession session);

    Optional<UserSession> findById(String sessionId);

    boolean isActive(String sessionId);

    void revoke(String sessionId);
}
