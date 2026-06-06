package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.persistence.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectKnowledgeSearchRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectKnowledgeVectorPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.KnowledgeSourceType;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ProjectKnowledgeChunk;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.RetrievedKnowledgeChunk;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class JdbcProjectKnowledgeVectorAdapter implements ProjectKnowledgeVectorPort {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public JdbcProjectKnowledgeVectorAdapter(NamedParameterJdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void replaceProjectChunks(UUID projectId, List<ProjectKnowledgeChunk> chunks) {
        jdbcTemplate.update("""
                        UPDATE intelligence.project_knowledge_chunks
                           SET active = FALSE
                         WHERE project_id = :projectId
                        """,
                new MapSqlParameterSource("projectId", projectId)
        );
        for (ProjectKnowledgeChunk chunk : chunks) {
            jdbcTemplate.update("""
                            INSERT INTO intelligence.project_knowledge_chunks (
                                id, project_id, project_name, source_type, source_id, source_name, content, embedding, metadata,
                                submitted_by, submitted_by_name, submitted_at, uploaded_by, uploaded_by_name, uploaded_at,
                                project_owner_id, project_status, campus_code, innovation_line_code, content_hash, chunk_index,
                                page_number, embedding_model, active, indexed_at
                            )
                            VALUES (
                                :id, :projectId, :projectName, :sourceType, :sourceId, :sourceName, :content,
                                CAST(:embedding AS vector), CAST(:metadata AS jsonb),
                                :submittedBy, :submittedByName, :submittedAt, :uploadedBy, :uploadedByName, :uploadedAt,
                                :projectOwnerId, :projectStatus, :campusCode, :innovationLineCode, :contentHash, :chunkIndex,
                                :pageNumber, :embeddingModel, :active, :indexedAt
                            )
                            """,
                    params(chunk)
            );
        }
    }

    @Override
    public List<RetrievedKnowledgeChunk> search(ProjectKnowledgeSearchRequest request) {
        var params = new MapSqlParameterSource()
                .addValue("embedding", vector(request.embedding()))
                .addValue("minimumScore", request.minimumScore())
                .addValue("limit", Math.max(request.limit(), 1))
                .addValue("sourceTypes", allowedSourceTypes());
        String sql = searchSql(request, params);
        return jdbcTemplate.query(sql,
                params,
                (rs, rowNum) -> mapRetrieved(rs)
        );
    }

    private String searchSql(ProjectKnowledgeSearchRequest request, MapSqlParameterSource params) {
        StringBuilder sql = new StringBuilder("""
                SELECT id, project_id, project_name, source_type, source_id, source_name, content, metadata::text AS metadata,
                       submitted_by, submitted_by_name, submitted_at, page_number, chunk_index,
                       (1 - (embedding <=> CAST(:embedding AS vector))) AS score
                 FROM intelligence.project_knowledge_chunks
                 WHERE active = TRUE
                   AND source_type IN (:sourceTypes)
                   AND (1 - (embedding <=> CAST(:embedding AS vector))) >= :minimumScore
                """);
        if (request.projectId() != null) {
            sql.append(" AND project_id = :projectId\n");
            params.addValue("projectId", request.projectId());
        }
        if (request.campusCode() != null && !request.campusCode().isBlank()) {
            sql.append(" AND campus_code = :campusCode\n");
            params.addValue("campusCode", request.campusCode().trim());
        }
        sql.append("""
                 ORDER BY embedding <=> CAST(:embedding AS vector)
                 LIMIT :limit
                """);
        return sql.toString();
    }

    @Override
    public List<ProjectKnowledgeChunk> listByProjectId(UUID projectId) {
        return jdbcTemplate.query("""
                        SELECT id, project_id, project_name, source_type, source_id, source_name, content, metadata::text AS metadata,
                               submitted_by, submitted_by_name, submitted_at, uploaded_by, uploaded_by_name, uploaded_at,
                               project_owner_id, project_status, campus_code, innovation_line_code, content_hash,
                               chunk_index, page_number, embedding_model, active, indexed_at
                         FROM intelligence.project_knowledge_chunks
                         WHERE project_id = :projectId
                           AND active = TRUE
                           AND source_type IN (:sourceTypes)
                         ORDER BY source_type ASC, source_name ASC, chunk_index ASC
                        """,
                new MapSqlParameterSource("projectId", projectId)
                        .addValue("sourceTypes", allowedSourceTypes()),
                (rs, rowNum) -> mapChunk(rs)
        );
    }

    private List<String> allowedSourceTypes() {
        return List.of(
                KnowledgeSourceType.INNOVATION_LINE.name(),
                KnowledgeSourceType.PROJECT_DOCUMENT.name(),
                KnowledgeSourceType.PROJECT_DOCUMENT_PDF_PAGE.name(),
                KnowledgeSourceType.PROJECT_TEAM_MEMBER.name()
        );
    }

    private MapSqlParameterSource params(ProjectKnowledgeChunk chunk) {
        return new MapSqlParameterSource()
                .addValue("id", chunk.id())
                .addValue("projectId", chunk.projectId())
                .addValue("projectName", chunk.projectName())
                .addValue("sourceType", chunk.sourceType().name())
                .addValue("sourceId", chunk.sourceId())
                .addValue("sourceName", chunk.sourceName())
                .addValue("content", chunk.content())
                .addValue("embedding", vector(chunk.embedding()))
                .addValue("metadata", metadata(chunk.metadata()))
                .addValue("submittedBy", chunk.submittedBy())
                .addValue("submittedByName", chunk.submittedByName())
                .addValue("submittedAt", JdbcTimeParameter.timestamptz(chunk.submittedAt()), JdbcTimeParameter.TIMESTAMPTZ)
                .addValue("uploadedBy", chunk.uploadedBy())
                .addValue("uploadedByName", chunk.uploadedByName())
                .addValue("uploadedAt", JdbcTimeParameter.timestamptz(chunk.uploadedAt()), JdbcTimeParameter.TIMESTAMPTZ)
                .addValue("projectOwnerId", chunk.projectOwnerId())
                .addValue("projectStatus", chunk.projectStatus())
                .addValue("campusCode", chunk.campusCode())
                .addValue("innovationLineCode", chunk.innovationLineCode())
                .addValue("contentHash", chunk.contentHash())
                .addValue("chunkIndex", chunk.chunkIndex())
                .addValue("pageNumber", chunk.pageNumber())
                .addValue("embeddingModel", chunk.embeddingModel())
                .addValue("active", chunk.active())
                .addValue("indexedAt", JdbcTimeParameter.timestamptz(chunk.indexedAt()), JdbcTimeParameter.TIMESTAMPTZ);
    }

    private ProjectKnowledgeChunk mapChunk(ResultSet rs) throws SQLException {
        return new ProjectKnowledgeChunk(
                rs.getObject("id", UUID.class),
                rs.getObject("project_id", UUID.class),
                rs.getString("project_name"),
                KnowledgeSourceType.valueOf(rs.getString("source_type")),
                rs.getObject("source_id", UUID.class),
                rs.getString("source_name"),
                rs.getString("content"),
                List.of(),
                metadata(rs.getString("metadata")),
                rs.getObject("submitted_by", UUID.class),
                rs.getString("submitted_by_name"),
                instant(rs, "submitted_at"),
                rs.getObject("uploaded_by", UUID.class),
                rs.getString("uploaded_by_name"),
                instant(rs, "uploaded_at"),
                rs.getObject("project_owner_id", UUID.class),
                rs.getString("project_status"),
                rs.getString("campus_code"),
                rs.getString("innovation_line_code"),
                rs.getString("content_hash"),
                rs.getInt("chunk_index"),
                integer(rs, "page_number"),
                rs.getString("embedding_model"),
                rs.getBoolean("active"),
                instant(rs, "indexed_at")
        );
    }

    private RetrievedKnowledgeChunk mapRetrieved(ResultSet rs) throws SQLException {
        return new RetrievedKnowledgeChunk(
                rs.getObject("id", UUID.class),
                rs.getObject("project_id", UUID.class),
                rs.getString("project_name"),
                KnowledgeSourceType.valueOf(rs.getString("source_type")),
                rs.getObject("source_id", UUID.class),
                rs.getString("source_name"),
                rs.getString("content"),
                metadata(rs.getString("metadata")),
                rs.getObject("submitted_by", UUID.class),
                rs.getString("submitted_by_name"),
                instant(rs, "submitted_at"),
                integer(rs, "page_number"),
                rs.getInt("chunk_index"),
                rs.getDouble("score")
        );
    }

    private String vector(List<Double> values) {
        if (values == null || values.isEmpty()) {
            throw new BusinessException("AI_EMPTY_VECTOR", "Embedding vector cannot be empty");
        }
        return values.stream().map(String::valueOf).collect(Collectors.joining(",", "[", "]"));
    }

    private String metadata(Map<String, Object> value) {
        try {
            return objectMapper.writeValueAsString(value == null ? Map.of() : value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException("AI_METADATA_SERIALIZATION_ERROR", "Unable to serialize AI metadata");
        }
    }

    private Map<String, Object> metadata(String value) {
        if (value == null || value.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(value, new TypeReference<>() {
            });
        } catch (JsonProcessingException exception) {
            return Map.of();
        }
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }

    private Integer integer(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }
}
