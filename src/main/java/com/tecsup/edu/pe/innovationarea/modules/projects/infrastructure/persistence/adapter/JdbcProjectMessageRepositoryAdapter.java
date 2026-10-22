package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectMessageRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMessage;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMessageAttachment;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcProjectMessageRepositoryAdapter implements ProjectMessageRepositoryPort {
    private final NamedParameterJdbcTemplate jdbc;

    public JdbcProjectMessageRepositoryAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public ProjectMessage save(ProjectMessage message) {
        jdbc.update("""
                INSERT INTO projects.project_messages(id, project_id, author_id, body, created_at)
                VALUES (:id, :project, :author, :body, :created)
                """, new MapSqlParameterSource().addValue("id", message.id()).addValue("project", message.projectId())
                .addValue("author", message.authorId()).addValue("body", message.body())
                .addValue("created", Timestamp.from(message.createdAt())));
        for (var attachment : message.attachments()) {
            jdbc.update("""
                    INSERT INTO projects.project_message_attachments
                    (id, message_id, file_name, content_type, file_size, storage_key)
                    VALUES (:id, :message, :fileName, :contentType, :size, :storageKey)
                    """, new MapSqlParameterSource().addValue("id", attachment.id())
                    .addValue("message", message.id()).addValue("fileName", attachment.fileName())
                    .addValue("contentType", attachment.contentType()).addValue("size", attachment.size())
                    .addValue("storageKey", attachment.storageKey()));
        }
        return findById(message.projectId(), message.id()).orElseThrow();
    }

    @Override
    public List<ProjectMessage> list(UUID projectId, UUID afterId, int limit) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("project", projectId).addValue("limit", limit);
        String sql;
        if (afterId == null) {
            sql = """
                    SELECT recent.* FROM (
                        SELECT m.*, u.full_name AS author_name FROM projects.project_messages m
                        JOIN auth.users u ON u.id = m.author_id
                        WHERE m.project_id = :project ORDER BY m.created_at DESC, m.id DESC LIMIT :limit
                    ) recent ORDER BY recent.created_at ASC, recent.id ASC
                    """;
        } else {
            var cursor = jdbc.query("SELECT created_at FROM projects.project_messages WHERE id = :after AND project_id = :project",
                    new MapSqlParameterSource().addValue("after", afterId).addValue("project", projectId),
                    (row, index) -> row.getTimestamp("created_at").toInstant()).stream().findFirst()
                    .orElseThrow(() -> new BusinessException("PROJECT_MESSAGE_CURSOR_INVALID", "El cursor no pertenece a este proyecto"));
            params.addValue("cursorTime", Timestamp.from(cursor)).addValue("cursorId", afterId);
            sql = """
                    SELECT m.*, u.full_name AS author_name FROM projects.project_messages m
                    JOIN auth.users u ON u.id = m.author_id
                    WHERE m.project_id = :project
                      AND (m.created_at, m.id) > (:cursorTime, :cursorId)
                    ORDER BY m.created_at ASC, m.id ASC LIMIT :limit
                    """;
        }
        return enrich(jdbc.query(sql, params, (row, index) -> new MessageRow(
                row.getObject("id", UUID.class), row.getObject("project_id", UUID.class),
                row.getObject("author_id", UUID.class), row.getString("author_name"),
                row.getString("body"), row.getTimestamp("created_at").toInstant())));
    }

    @Override
    public Optional<ProjectMessage> findById(UUID projectId, UUID messageId) {
        var rows = jdbc.query("""
                SELECT m.*, u.full_name AS author_name FROM projects.project_messages m
                JOIN auth.users u ON u.id = m.author_id
                WHERE m.project_id = :project AND m.id = :message
                """, new MapSqlParameterSource().addValue("project", projectId).addValue("message", messageId),
                (row, index) -> new MessageRow(row.getObject("id", UUID.class),
                        row.getObject("project_id", UUID.class), row.getObject("author_id", UUID.class),
                        row.getString("author_name"), row.getString("body"),
                        row.getTimestamp("created_at").toInstant()));
        return enrich(rows).stream().findFirst();
    }

    private List<ProjectMessage> enrich(List<MessageRow> rows) {
        if (rows.isEmpty()) {
            return List.of();
        }
        var ids = rows.stream().map(MessageRow::id).toList();
        Map<UUID, List<ProjectMessageAttachment>> attachments = new HashMap<>();
        jdbc.query("""
                SELECT * FROM projects.project_message_attachments
                WHERE message_id IN (:ids) ORDER BY file_name, id
                """, Map.of("ids", ids), row -> {
            UUID messageId = row.getObject("message_id", UUID.class);
            attachments.computeIfAbsent(messageId, ignored -> new ArrayList<>()).add(
                    new ProjectMessageAttachment(row.getObject("id", UUID.class), row.getString("file_name"),
                            row.getString("content_type"), row.getLong("file_size"), row.getString("storage_key")));
        });
        return rows.stream().map(row -> new ProjectMessage(row.id(), row.projectId(), row.authorId(),
                row.authorName(), row.body(), row.createdAt(), attachments.getOrDefault(row.id(), List.of()))).toList();
    }

    private record MessageRow(UUID id, UUID projectId, UUID authorId, String authorName, String body, Instant createdAt) {}
}
