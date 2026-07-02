package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.imports.persistence;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportBatchRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportBatch;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportBatchStatus;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportError;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRow;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRowData;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRowStatus;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class JdbcUserImportBatchAdapter implements UserImportBatchRepositoryPort {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcUserImportBatchAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public UserImportBatch saveBatch(UserImportBatch batch) {
        String sql = """
                INSERT INTO users.user_import_batches (
                    id, original_file_name, status, total_rows, valid_rows, invalid_rows,
                    created_rows, failed_rows, error_message, created_by, confirmed_by,
                    created_at, confirmed_at, started_at, finished_at
                ) VALUES (
                    :id, :originalFileName, :status, :totalRows, :validRows, :invalidRows,
                    :createdRows, :failedRows, :errorMessage, :createdBy, :confirmedBy,
                    :createdAt, :confirmedAt, :startedAt, :finishedAt
                )
                """;
        jdbcTemplate.update(sql, batchParams(batch));
        return batch;
    }

    @Override
    public void saveRows(List<UserImportRow> rows) {
        String sql = """
                INSERT INTO users.user_import_rows (
                    id, batch_id, row_number, status, first_name, last_name, institutional_email,
                    personal_email, dni, phone, campus_code, career_code, area_code, user_type,
                    requested_status, resolved_provider, resolved_status, errors, created_user_id,
                    processed_at, created_at
                ) VALUES (
                    :id, :batchId, :rowNumber, :status, :firstName, :lastName, :institutionalEmail,
                    :personalEmail, :dni, :phone, :campusCode, :careerCode, :areaCode, :userType,
                    :requestedStatus, :resolvedProvider, :resolvedStatus, :errors, :createdUserId,
                    :processedAt, :createdAt
                )
                """;
        jdbcTemplate.batchUpdate(sql, rows.stream().map(this::rowParams).toArray(MapSqlParameterSource[]::new));
    }

    @Override
    public Optional<UserImportBatch> findBatchById(UUID batchId) {
        String sql = "SELECT * FROM users.user_import_batches WHERE id = :id";
        var rows = jdbcTemplate.query(sql, new MapSqlParameterSource("id", batchId), batchMapper());
        return rows.stream().findFirst();
    }

    @Override
    public PagedResult<UserImportRow> findRows(UUID batchId, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 200);
        String countSql = "SELECT COUNT(*) FROM users.user_import_rows WHERE batch_id = :batchId";
        String dataSql = """
                SELECT * FROM users.user_import_rows
                WHERE batch_id = :batchId
                ORDER BY row_number ASC
                LIMIT :limit OFFSET :offset
                """;
        var params = new MapSqlParameterSource()
                .addValue("batchId", batchId)
                .addValue("limit", safeSize)
                .addValue("offset", safePage * safeSize);
        long total = jdbcTemplate.queryForObject(countSql, params, Long.class);
        var content = jdbcTemplate.query(dataSql, params, rowMapper());
        int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / safeSize);
        return new PagedResult<>(
                content,
                safePage,
                safeSize,
                total,
                totalPages,
                safePage == 0,
                totalPages == 0 || safePage >= totalPages - 1
        );
    }

    @Override
    public List<UserImportRow> findRowsByStatus(UUID batchId, UserImportRowStatus status) {
        String sql = """
                SELECT * FROM users.user_import_rows
                WHERE batch_id = :batchId AND status = :status
                ORDER BY row_number ASC
                """;
        var params = new MapSqlParameterSource()
                .addValue("batchId", batchId)
                .addValue("status", status.name());
        return jdbcTemplate.query(sql, params, rowMapper());
    }

    @Override
    public UserImportBatch markProcessing(UUID batchId, UUID actorId, Instant now) {
        String sql = """
                UPDATE users.user_import_batches
                   SET status = 'PROCESSING',
                       confirmed_by = :actorId,
                       confirmed_at = :now,
                       started_at = :now
                 WHERE id = :batchId
                """;
        jdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("batchId", batchId)
                .addValue("actorId", actorId)
                .addValue("now", Timestamp.from(now)));
        return findBatchById(batchId).orElseThrow();
    }

    @Override
    public void markRowCreated(UUID rowId, UUID createdUserId, Instant now) {
        String sql = """
                UPDATE users.user_import_rows
                   SET status = 'CREATED',
                       created_user_id = :createdUserId,
                       processed_at = :now
                 WHERE id = :rowId
                """;
        jdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("rowId", rowId)
                .addValue("createdUserId", createdUserId)
                .addValue("now", Timestamp.from(now)));
    }

    @Override
    public void markRowFailed(UUID rowId, String errorMessage, Instant now) {
        String sql = """
                UPDATE users.user_import_rows
                   SET status = 'FAILED',
                       errors = :errors,
                       processed_at = :now
                 WHERE id = :rowId
                """;
        jdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("rowId", rowId)
                .addValue("errors", "system=" + errorMessage)
                .addValue("now", Timestamp.from(now)));
    }

    @Override
    public UserImportBatch finishBatch(UUID batchId, UserImportBatchStatus status, int createdRows, int failedRows, String errorMessage, Instant now) {
        String sql = """
                UPDATE users.user_import_batches
                   SET status = :status,
                       created_rows = :createdRows,
                       failed_rows = :failedRows,
                       error_message = :errorMessage,
                       finished_at = :now
                 WHERE id = :batchId
                """;
        jdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("batchId", batchId)
                .addValue("status", status.name())
                .addValue("createdRows", createdRows)
                .addValue("failedRows", failedRows)
                .addValue("errorMessage", errorMessage)
                .addValue("now", Timestamp.from(now)));
        return findBatchById(batchId).orElseThrow();
    }

    private MapSqlParameterSource batchParams(UserImportBatch batch) {
        return new MapSqlParameterSource()
                .addValue("id", batch.id())
                .addValue("originalFileName", batch.originalFileName())
                .addValue("status", batch.status().name())
                .addValue("totalRows", batch.totalRows())
                .addValue("validRows", batch.validRows())
                .addValue("invalidRows", batch.invalidRows())
                .addValue("createdRows", batch.createdRows())
                .addValue("failedRows", batch.failedRows())
                .addValue("errorMessage", batch.errorMessage())
                .addValue("createdBy", batch.createdBy())
                .addValue("confirmedBy", batch.confirmedBy())
                .addValue("createdAt", timestamp(batch.createdAt()))
                .addValue("confirmedAt", timestamp(batch.confirmedAt()))
                .addValue("startedAt", timestamp(batch.startedAt()))
                .addValue("finishedAt", timestamp(batch.finishedAt()));
    }

    private MapSqlParameterSource rowParams(UserImportRow row) {
        var data = row.data();
        return new MapSqlParameterSource()
                .addValue("id", row.id())
                .addValue("batchId", row.batchId())
                .addValue("rowNumber", row.rowNumber())
                .addValue("status", row.status().name())
                .addValue("firstName", data.firstName())
                .addValue("lastName", data.lastName())
                .addValue("institutionalEmail", data.institutionalEmail())
                .addValue("personalEmail", data.personalEmail())
                .addValue("dni", data.dni())
                .addValue("phone", data.phone())
                .addValue("campusCode", data.campusCode())
                .addValue("careerCode", data.careerCode())
                .addValue("areaCode", data.areaCode())
                .addValue("userType", data.userType())
                .addValue("requestedStatus", data.requestedStatus())
                .addValue("resolvedProvider", row.resolvedProvider())
                .addValue("resolvedStatus", row.resolvedStatus())
                .addValue("errors", encodeErrors(row.errors()))
                .addValue("createdUserId", row.createdUserId())
                .addValue("processedAt", timestamp(row.processedAt()))
                .addValue("createdAt", timestamp(row.createdAt()));
    }

    private RowMapper<UserImportBatch> batchMapper() {
        return (rs, rowNum) -> new UserImportBatch(
                uuid(rs, "id"),
                rs.getString("original_file_name"),
                UserImportBatchStatus.valueOf(rs.getString("status")),
                rs.getInt("total_rows"),
                rs.getInt("valid_rows"),
                rs.getInt("invalid_rows"),
                rs.getInt("created_rows"),
                rs.getInt("failed_rows"),
                rs.getString("error_message"),
                uuid(rs, "created_by"),
                uuid(rs, "confirmed_by"),
                instant(rs, "created_at"),
                instant(rs, "confirmed_at"),
                instant(rs, "started_at"),
                instant(rs, "finished_at")
        );
    }

    private RowMapper<UserImportRow> rowMapper() {
        return (rs, rowNum) -> new UserImportRow(
                uuid(rs, "id"),
                uuid(rs, "batch_id"),
                rs.getInt("row_number"),
                UserImportRowStatus.valueOf(rs.getString("status")),
                new UserImportRowData(
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("institutional_email"),
                        rs.getString("personal_email"),
                        rs.getString("dni"),
                        rs.getString("phone"),
                        rs.getString("campus_code"),
                        rs.getString("career_code"),
                        rs.getString("area_code"),
                        rs.getString("user_type"),
                        rs.getString("requested_status")
                ),
                rs.getString("resolved_provider"),
                rs.getString("resolved_status"),
                decodeErrors(rs.getString("errors")),
                uuid(rs, "created_user_id"),
                instant(rs, "processed_at"),
                instant(rs, "created_at")
        );
    }

    private String encodeErrors(List<UserImportError> errors) {
        if (errors == null || errors.isEmpty()) {
            return null;
        }
        return errors.stream()
                .map(error -> error.field() + "=" + error.message().replace("|", "/"))
                .reduce((left, right) -> left + "|" + right)
                .orElse(null);
    }

    private List<UserImportError> decodeErrors(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split("\\|"))
                .map(item -> {
                    int separator = item.indexOf('=');
                    if (separator < 0) {
                        return new UserImportError("system", item);
                    }
                    return new UserImportError(item.substring(0, separator), item.substring(separator + 1));
                })
                .toList();
    }

    private UUID uuid(ResultSet rs, String column) throws SQLException {
        Object value = rs.getObject(column);
        return value == null ? null : (UUID) value;
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }

    private Timestamp timestamp(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }
}
