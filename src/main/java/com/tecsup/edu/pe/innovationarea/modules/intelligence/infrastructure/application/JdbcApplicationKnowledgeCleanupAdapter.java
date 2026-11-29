package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.application;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationKnowledgeCleanupPort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class JdbcApplicationKnowledgeCleanupAdapter implements ApplicationKnowledgeCleanupPort {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcApplicationKnowledgeCleanupAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void deactivateDocumentChunks(UUID applicationId, UUID documentId) {
        jdbcTemplate.update("""
                        UPDATE intelligence.application_knowledge_chunks
                           SET active = FALSE
                         WHERE application_id = :applicationId
                           AND source_id = :documentId
                           AND source_type IN ('APPLICATION_DOCUMENT', 'APPLICATION_DOCUMENT_PDF_PAGE')
                        """,
                new MapSqlParameterSource()
                        .addValue("applicationId", applicationId)
                        .addValue("documentId", documentId)
        );
    }
}
