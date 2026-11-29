package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.CertificatePdfPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.CertificateRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectCertificate;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class ProjectCertificatesService {
    private final CertificateRepositoryPort certificates;
    private final CertificatePdfPort pdf;

    public ProjectCertificatesService(CertificateRepositoryPort certificates, CertificatePdfPort pdf) {
        this.certificates = certificates;
        this.pdf = pdf;
    }

    public List<ProjectCertificate> list(UUID recipient) {
        return certificates.findByRecipient(recipient);
    }

    public Download download(UUID recipient, UUID id) throws IOException {
        var certificate = list(recipient).stream().filter(item -> item.id().equals(id))
                .findFirst().orElseThrow(() -> new ResourceNotFoundException("CERTIFICATE_NOT_FOUND", "No se encontró el certificado"));
        return new Download(certificate.code() + ".pdf", pdf.render(certificate));
    }

    public Download downloadAll(UUID recipient) throws IOException {
        var output = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(output)) {
            for (var certificate : list(recipient)) {
                zip.putNextEntry(new ZipEntry(certificate.code() + ".pdf"));
                zip.write(pdf.render(certificate));
                zip.closeEntry();
            }
        }
        return new Download("certificados.zip", output.toByteArray());
    }

    public record Download(String filename, byte[] bytes) {}
}
