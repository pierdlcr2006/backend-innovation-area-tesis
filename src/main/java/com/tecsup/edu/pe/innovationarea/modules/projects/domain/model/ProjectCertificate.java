package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import java.time.LocalDate;
import java.util.UUID;

public record ProjectCertificate(UUID id, String code, String title, String recipientName,
                                 String description, LocalDate issuedOn, boolean verified, String imageKey) {}
