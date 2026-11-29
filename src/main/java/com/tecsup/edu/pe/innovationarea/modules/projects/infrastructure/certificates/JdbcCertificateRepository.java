package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.certificates;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.CertificateRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectCertificate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public class JdbcCertificateRepository implements CertificateRepositoryPort {
    private final JdbcTemplate jdbc;

    public JdbcCertificateRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<ProjectCertificate> findByRecipient(UUID recipientId) {
        return jdbc.query("""
                SELECT id, code, title, recipient_name, description, issued_on, verified, image_key
                FROM projects.certificates WHERE user_id = ? ORDER BY issued_on DESC, id
                """, (rs, row) -> new ProjectCertificate(rs.getObject("id", UUID.class), rs.getString("code"),
                rs.getString("title"), rs.getString("recipient_name"), rs.getString("description"),
                rs.getObject("issued_on", LocalDate.class), rs.getBoolean("verified"), rs.getString("image_key")), recipientId);
    }
}
