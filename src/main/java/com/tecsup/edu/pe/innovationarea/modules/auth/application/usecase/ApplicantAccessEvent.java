package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import java.util.UUID;

public record ApplicantAccessEvent(UUID requestId, UUID userId, boolean requested, boolean approved) {}
