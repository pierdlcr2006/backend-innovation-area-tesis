package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectCertificate;
import java.util.List;
import java.util.UUID;

public interface CertificateRepositoryPort {
    List<ProjectCertificate> findByRecipient(UUID recipientId);
}
