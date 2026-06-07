package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.persistence.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationKnowledgeSearchRequest;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationKnowledgeVectorPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.KnowledgeSourceType;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ApplicationKnowledgeChunk;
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
public class JdbcApplicationKnowledgeVectorAdapter implements ApplicationKnowledgeVectorPort {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public JdbcApplicationKnowledgeVectorAdapter(NamedParameterJdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void replaceApplicationChunks(UUID applicationId, List<ApplicationKnowledgeChunk> chunks) {
        jdbcTemplate.update("""
                        UPDATE intelligence.application_knowledge_chunks
                           SET active = FALSE
                         WHERE application_id = :applicationId
                        """,
                new MapSqlParameterSource("applicationId", applicationId)
        );
        for (ApplicationKnowledgeChunk chunk : chunks) {
            jdbcTemplate.update("""
                            INSERT INTO intelligence.application_knowledge_chunks (
                                id, application_id, application_title, source_type, source_id, source_name, content, embedding, metadata,
                                submitted_by, submitted_by_name, submitted_at, uploaded_by, uploaded_by_name, uploaded_at,
                                applicant_user_id, application_status, campus_code, innovation_line_code, content_hash, chunk_index,
                                page_number, embedding_model, active, indexed_at
                            )
                            VALUES (
                                :id, :applicationId, :applicationTitle, :sourceType, :sourceId, :sourceName, :content,
                                CAST(:embedding AS vector), CAST(:metadata AS jsonb),
                                :submittedBy, :submittedByName, :submittedAt, :uploadedBy, :uploadedByName, :uploadedAt,
                                :applicantUserId, :applicationStatus, :campusCode, :innovationLineCode, :contentHash, :chunkIndex,
                                :pageNumber, :embeddingModel, :active, :indexedAt
                            )
                            """,
                    params(chunk)
            );
        }
    }

    @Override
    public boolean hasActiveChunksByApplicationId(UUID applicationId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                        SELECT EXISTS (
                            SELECT 1
                              FROM intelligence.application_knowledge_chunks
                             WHERE application_id = :applicationId
                               AND active = TRUE
                               AND source_type IN (:sourceTypes)
                        )
                        """,
                new MapSqlParameterSource("applicationId", applicationId)
                        .addValue("sourceTypes", allowedSourceTypes()),
                Boolean.class
        );
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public List<RetrievedKnowledgeChunk> search(ApplicationKnowledgeSearchRequest request) {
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

    private String searchSql(ApplicationKnowledgeSearchRequest request, MapSqlParameterSource params) {
        StringBuilder sql = new StringBuilder("""
                SELECT id, application_id, application_title, source_type, source_id, source_name, content, metadata::text AS metadata,
                       submitted_by, submitted_by_name, submitted_at, page_number, chunk_index,
                       (1 - (embedding <=> CAST(:embedding AS vector))) AS score
                 FROM intelligence.application_knowledge_chunks
                 WHERE active = TRUE
                   AND source_type IN (:sourceTypes)
                   AND (1 - (embedding <=> CAST(:embedding AS vector))) >= :minimumScore
                """);
        if (request.applicationId() != null) {
            sql.append(" AND application_id = :applicationId\n");
            params.addValue("applicationId", request.applicationId());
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
    public List<ApplicationKnowledgeChunk> listByApplicationId(UUID applicationId) {
        return jdbcTemplate.query("""
                        SELECT id, application_id, application_title, source_type, source_id, source_name, content, metadata::text AS metadata,
                               submitted_by, submitted_by_name, submitted_at, uploaded_by, uploaded_by_name, uploaded_at,
                               applicant_user_id, application_status, campus_code, innovation_line_code, content_hash,
                               chunk_index, page_number, embedding_model, active, indexed_at
                         FROM intelligence.application_knowledge_chunks
                         WHERE application_id = :applicationId
                           AND active = TRUE
                           AND source_type IN (:sourceTypes)
                         ORDER BY source_type ASC, source_name ASC, chunk_index ASC
                        """,
                new MapSqlParameterSource("applicationId", applicationId)
                        .addValue("sourceTypes", allowedSourceTypes()),
                (rs, rowNum) -> mapChunk(rs)
        );
    }

    private List<String> allowedSourceTypes() {
        return List.of(
                KnowledgeSourceType.APPLICATION_PROFILE.name(),
                KnowledgeSourceType.APPLICATION_DOCUMENT.name(),
                KnowledgeSourceType.APPLICATION_DOCUMENT_PDF_PAGE.name(),
                KnowledgeSourceType.APPLICATION_MEMBER.name()
        );
    }

    private MapSqlParameterSource params(ApplicationKnowledgeChunk chunk) {
        return new MapSqlParameterSource()
                .addValue("id", chunk.id())
                .addValue("applicationId", chunk.applicationId())
                .addValue("applicationTitle", chunk.applicationTitle())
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
                .addValue("applicantUserId", chunk.applicantUserId())
                .addValue("applicationStatus", chunk.applicationStatus())
                .addValue("campusCode", chunk.campusCode())
                .addValue("innovationLineCode", chunk.innovationLineCode())
                .addValue("contentHash", chunk.contentHash())
                .addValue("chunkIndex", chunk.chunkIndex())
                .addValue("pageNumber", chunk.pageNumber())
                .addValue("embeddingModel", chunk.embeddingModel())
                .addValue("active", chunk.active())
                .addValue("indexedAt", JdbcTimeParameter.timestamptz(chunk.indexedAt()), JdbcTimeParameter.TIMESTAMPTZ);
    }

    private ApplicationKnowledgeChunk mapChunk(ResultSet rs) throws SQLException {
        return new ApplicationKnowledgeChunk(
                rs.getObject("id", UUID.class),
                rs.getObject("application_id", UUID.class),
                rs.getString("application_title"),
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
                rs.getObject("applicant_user_id", UUID.class),
                rs.getString("application_status"),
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
                rs.getObject("application_id", UUID.class),
                rs.getString("application_title"),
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
