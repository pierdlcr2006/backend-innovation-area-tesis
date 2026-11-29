package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.imports.outbox;

import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.AccountActivationPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.AccountActivationOutboxPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.AccountActivationOutboxMessage;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.AccountActivationOutboxStatus;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class JdbcAccountActivationOutboxAdapter implements AccountActivationOutboxPort, AccountActivationPort {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final Clock clock;

    public JdbcAccountActivationOutboxAdapter(NamedParameterJdbcTemplate jdbcTemplate, Clock clock) {
        this.jdbcTemplate = jdbcTemplate;
        this.clock = clock;
    }

    @Override
    public void sendActivation(UUID userId, Email email, String fullName) {
        enqueue(userId, email, fullName, clock.instant());
    }

    @Override
    public void enqueue(UUID userId, Email email, String fullName, Instant now) {
        String sql = """
                INSERT INTO users.user_import_activation_outbox (
                    id, user_id, email, full_name, status, attempts, last_error,
                    next_attempt_at, created_at, sent_at
                ) VALUES (
                    :id, :userId, :email, :fullName, 'PENDING', 0, NULL,
                    :now, :now, NULL
                )
                """;
        jdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("id", UUID.randomUUID())
                .addValue("userId", userId)
                .addValue("email", email.value())
                .addValue("fullName", fullName)
                .addValue("now", Timestamp.from(now)));
    }

    @Override
    public List<AccountActivationOutboxMessage> findPending(int limit, Instant now) {
        String sql = """
                SELECT * FROM users.user_import_activation_outbox
                WHERE status = 'PENDING' AND next_attempt_at <= :now
                ORDER BY created_at ASC
                LIMIT :limit
                """;
        return jdbcTemplate.query(sql, new MapSqlParameterSource()
                .addValue("now", Timestamp.from(now))
                .addValue("limit", limit), mapper());
    }

    @Override
    public void markSent(UUID messageId, Instant now) {
        String sql = """
                UPDATE users.user_import_activation_outbox
                   SET status = 'SENT',
                       sent_at = :now,
                       last_error = NULL
                 WHERE id = :id
                """;
        jdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("id", messageId)
                .addValue("now", Timestamp.from(now)));
    }

    @Override
    public void markFailed(UUID messageId, String errorMessage, Instant nextAttemptAt, int maxAttempts) {
        String sql = """
                UPDATE users.user_import_activation_outbox
                   SET attempts = attempts + 1,
                       status = CASE WHEN attempts + 1 >= :maxAttempts THEN 'FAILED' ELSE 'PENDING' END,
                       last_error = :errorMessage,
                       next_attempt_at = :nextAttemptAt
                 WHERE id = :id
                """;
        jdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("id", messageId)
                .addValue("errorMessage", truncate(errorMessage))
                .addValue("nextAttemptAt", Timestamp.from(nextAttemptAt))
                .addValue("maxAttempts", maxAttempts));
    }

    private RowMapper<AccountActivationOutboxMessage> mapper() {
        return (rs, rowNum) -> new AccountActivationOutboxMessage(
                uuid(rs, "id"),
                uuid(rs, "user_id"),
                rs.getString("email"),
                rs.getString("full_name"),
                AccountActivationOutboxStatus.valueOf(rs.getString("status")),
                rs.getInt("attempts"),
                rs.getString("last_error"),
                instant(rs, "next_attempt_at"),
                instant(rs, "created_at"),
                instant(rs, "sent_at")
        );
    }

    private UUID uuid(ResultSet rs, String column) throws SQLException {
        Object value = rs.getObject(column);
        return value == null ? null : (UUID) value;
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }

    private String truncate(String value) {
        if (value == null) {
            return null;
        }
        return value.length() > 1000 ? value.substring(0, 1000) : value;
    }
}
