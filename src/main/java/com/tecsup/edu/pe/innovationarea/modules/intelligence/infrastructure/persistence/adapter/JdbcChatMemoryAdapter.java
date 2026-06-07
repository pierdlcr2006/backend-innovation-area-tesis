package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.persistence.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ChatMemoryPort;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatMessage;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatMessageRole;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatSession;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ChatSessionStatus;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.RetrievedKnowledgeChunk;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class JdbcChatMemoryAdapter implements ChatMemoryPort {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public JdbcChatMemoryAdapter(NamedParameterJdbcTemplate jdbcTemplate, ObjectMapper objectMapper, Clock clock) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Override
    public ChatSession saveSession(ChatSession session) {
        jdbcTemplate.update("""
                        INSERT INTO intelligence.chat_sessions (id, user_id, application_id, title, status, created_at, updated_at)
                        VALUES (:id, :userId, :applicationId, :title, :status, :createdAt, :updatedAt)
                        ON CONFLICT (id) DO UPDATE SET
                            application_id = EXCLUDED.application_id,
                            title = EXCLUDED.title,
                            status = EXCLUDED.status,
                            updated_at = EXCLUDED.updated_at
                        """,
                new MapSqlParameterSource()
                        .addValue("id", session.id())
                        .addValue("userId", session.userId())
                        .addValue("applicationId", session.applicationId())
                        .addValue("title", session.title())
                        .addValue("status", session.status().name())
                        .addValue("createdAt", JdbcTimeParameter.timestamptz(session.createdAt()), JdbcTimeParameter.TIMESTAMPTZ)
                        .addValue("updatedAt", JdbcTimeParameter.timestamptz(session.updatedAt()), JdbcTimeParameter.TIMESTAMPTZ)
        );
        return session;
    }

    @Override
    public Optional<ChatSession> findSession(UUID sessionId) {
        var result = jdbcTemplate.query("""
                        SELECT id, user_id, application_id, title, status, created_at, updated_at
                          FROM intelligence.chat_sessions
                         WHERE id = :id
                        """,
                new MapSqlParameterSource("id", sessionId),
                (rs, rowNum) -> mapSession(rs)
        );
        return result.stream().findFirst();
    }

    @Override
    public List<ChatSession> listSessions(UUID userId) {
        return jdbcTemplate.query("""
                        SELECT id, user_id, application_id, title, status, created_at, updated_at
                          FROM intelligence.chat_sessions
                         WHERE user_id = :userId
                         ORDER BY updated_at DESC
                        """,
                new MapSqlParameterSource("userId", userId),
                (rs, rowNum) -> mapSession(rs)
        );
    }

    @Override
    public List<ChatSession> listSessionsByApplicationId(UUID userId, UUID applicationId) {
        return jdbcTemplate.query("""
                        SELECT id, user_id, application_id, title, status, created_at, updated_at
                          FROM intelligence.chat_sessions
                         WHERE user_id = :userId
                           AND application_id = :applicationId
                         ORDER BY updated_at DESC
                        """,
                new MapSqlParameterSource()
                        .addValue("userId", userId)
                        .addValue("applicationId", applicationId),
                (rs, rowNum) -> mapSession(rs)
        );
    }

    @Override
    public ChatMessage saveMessage(ChatMessage message) {
        jdbcTemplate.update("""
                        INSERT INTO intelligence.chat_messages (id, session_id, role, content, created_at)
                        VALUES (:id, :sessionId, :role, :content, :createdAt)
                        """,
                new MapSqlParameterSource()
                        .addValue("id", message.id())
                        .addValue("sessionId", message.sessionId())
                        .addValue("role", message.role().name())
                        .addValue("content", message.content())
                        .addValue("createdAt", JdbcTimeParameter.timestamptz(message.createdAt()), JdbcTimeParameter.TIMESTAMPTZ)
        );
        jdbcTemplate.update("""
                        UPDATE intelligence.chat_sessions
                           SET updated_at = :updatedAt
                         WHERE id = :sessionId
                        """,
                new MapSqlParameterSource()
                        .addValue("updatedAt", JdbcTimeParameter.timestamptz(message.createdAt()), JdbcTimeParameter.TIMESTAMPTZ)
                        .addValue("sessionId", message.sessionId())
        );
        return message;
    }

    @Override
    public List<ChatMessage> listMessages(UUID sessionId) {
        return jdbcTemplate.query("""
                        SELECT id, session_id, role, content, created_at
                          FROM intelligence.chat_messages
                         WHERE session_id = :sessionId
                         ORDER BY created_at ASC, id ASC
                        """,
                new MapSqlParameterSource("sessionId", sessionId),
                (rs, rowNum) -> mapMessage(rs)
        );
    }

    @Override
    public List<ChatMessage> listRecentMessages(UUID sessionId, int limit) {
        List<ChatMessage> messages = new ArrayList<>(jdbcTemplate.query("""
                        SELECT id, session_id, role, content, created_at
                          FROM intelligence.chat_messages
                         WHERE session_id = :sessionId
                         ORDER BY created_at DESC, id DESC
                         LIMIT :limit
                        """,
                new MapSqlParameterSource()
                        .addValue("sessionId", sessionId)
                        .addValue("limit", Math.max(limit, 1)),
                (rs, rowNum) -> mapMessage(rs)
        ));
        Collections.reverse(messages);
        return messages;
    }

    @Override
    public void saveRetrievalSources(UUID assistantMessageId, List<RetrievedKnowledgeChunk> chunks) {
        for (RetrievedKnowledgeChunk chunk : chunks) {
            jdbcTemplate.update("""
                            INSERT INTO intelligence.chat_retrieval_sources (
                                id, message_id, chunk_id, application_id, application_title, source_type, source_id, source_name,
                                submitted_by, submitted_by_name, submitted_at, page_number, chunk_index, score, snippet, metadata, created_at
                            )
                            VALUES (
                                :id, :messageId, :chunkId, :applicationId, :applicationTitle, :sourceType, :sourceId, :sourceName,
                                :submittedBy, :submittedByName, :submittedAt, :pageNumber, :chunkIndex, :score, :snippet,
                                CAST(:metadata AS jsonb), :createdAt
                            )
                            """,
                    new MapSqlParameterSource()
                            .addValue("id", UUID.randomUUID())
                            .addValue("messageId", assistantMessageId)
                            .addValue("chunkId", chunk.id())
                            .addValue("applicationId", chunk.applicationId())
                            .addValue("applicationTitle", chunk.applicationTitle())
                            .addValue("sourceType", chunk.sourceType().name())
                            .addValue("sourceId", chunk.sourceId())
                            .addValue("sourceName", chunk.sourceName())
                            .addValue("submittedBy", chunk.submittedBy())
                            .addValue("submittedByName", chunk.submittedByName())
                            .addValue("submittedAt", JdbcTimeParameter.timestamptz(chunk.submittedAt()), JdbcTimeParameter.TIMESTAMPTZ)
                            .addValue("pageNumber", chunk.pageNumber())
                            .addValue("chunkIndex", chunk.chunkIndex())
                            .addValue("score", chunk.score())
                            .addValue("snippet", snippet(chunk.content(), 700))
                            .addValue("metadata", metadata(chunk.metadata()))
                            .addValue("createdAt", JdbcTimeParameter.timestamptz(clock.instant()), JdbcTimeParameter.TIMESTAMPTZ)
            );
        }
    }

    private ChatSession mapSession(ResultSet rs) throws SQLException {
        return new ChatSession(
                rs.getObject("id", UUID.class),
                rs.getObject("user_id", UUID.class),
                rs.getObject("application_id", UUID.class),
                rs.getString("title"),
                ChatSessionStatus.valueOf(rs.getString("status")),
                instant(rs, "created_at"),
                instant(rs, "updated_at")
        );
    }

    private ChatMessage mapMessage(ResultSet rs) throws SQLException {
        return new ChatMessage(
                rs.getObject("id", UUID.class),
                rs.getObject("session_id", UUID.class),
                ChatMessageRole.valueOf(rs.getString("role")),
                rs.getString("content"),
                instant(rs, "created_at")
        );
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }

    private String metadata(Map<String, Object> value) {
        try {
            return objectMapper.writeValueAsString(value == null ? Map.of() : value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException("AI_METADATA_SERIALIZATION_ERROR", "Unable to serialize AI source metadata");
        }
    }

    private static String snippet(String value, int maxLength) {
        String normalized = value == null ? "" : value.replaceAll("\\s+", " ").trim();
        return normalized.length() <= maxLength ? normalized : normalized.substring(0, maxLength);
    }
}
