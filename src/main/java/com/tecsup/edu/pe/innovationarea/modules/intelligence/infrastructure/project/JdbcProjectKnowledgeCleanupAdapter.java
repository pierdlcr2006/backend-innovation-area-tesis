package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.project;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectKnowledgeCleanupPort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class JdbcProjectKnowledgeCleanupAdapter implements ProjectKnowledgeCleanupPort {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcProjectKnowledgeCleanupAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void deactivateDocumentChunks(UUID projectId, UUID documentId) {
        jdbcTemplate.update("""
                        UPDATE intelligence.project_knowledge_chunks
                           SET active = FALSE
                         WHERE project_id = :projectId
                           AND source_id = :documentId
                           AND source_type IN ('PROJECT_DOCUMENT', 'PROJECT_DOCUMENT_PDF', 'PROJECT_DOCUMENT_PDF_PAGE')
                        """,
                new MapSqlParameterSource()
                        .addValue("projectId", projectId)
                        .addValue("documentId", documentId)
        );
    }
}
