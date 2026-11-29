package com.tecsup.edu.pe.innovationarea.modules.auth.domain.model;

import java.time.Instant;
import java.util.UUID;

public record ApplicantAccessRequest(UUID id, UUID userId, String fullName, String email,
                                     Instant requestedAt, Instant approvedAt, Instant rejectedAt, String rejectionReason) {}
