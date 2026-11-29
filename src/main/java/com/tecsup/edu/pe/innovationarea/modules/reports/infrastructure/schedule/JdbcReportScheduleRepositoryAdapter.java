package com.tecsup.edu.pe.innovationarea.modules.reports.infrastructure.schedule;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out.ReportScheduleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFormat;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportSchedule;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class JdbcReportScheduleRepositoryAdapter implements ReportScheduleRepositoryPort {

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcReportScheduleRepositoryAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void create(ReportSchedule schedule) {
        jdbc.update("""
                INSERT INTO reports.report_schedules
                (id, report_type, format, cron_expression, time_zone, recipient_email, created_by,
                 date_from, date_to, campus_code, report_status, active, next_run_at, created_at)
                VALUES (:id, :type, :format, :cron, :zone, :email, :creator,
                        :dateFrom, :dateTo, :campus, :status, TRUE, :nextRun, :createdAt)
                """, new MapSqlParameterSource()
                .addValue("id", schedule.id())
                .addValue("type", schedule.type().name())
                .addValue("format", schedule.format().name())
                .addValue("cron", schedule.cron())
                .addValue("zone", schedule.timeZone())
                .addValue("email", schedule.email())
                .addValue("creator", schedule.createdBy())
                .addValue("dateFrom", date(schedule.filter().from()))
                .addValue("dateTo", date(schedule.filter().to()))
                .addValue("campus", schedule.filter().campusCode())
                .addValue("status", schedule.filter().status())
                .addValue("nextRun", timestamp(schedule.nextRunAt()))
                .addValue("createdAt", timestamp(schedule.createdAt())));
    }

    @Override
    public List<ReportSchedule> listByCreator(UUID creatorId) {
        return jdbc.query("SELECT * FROM reports.report_schedules WHERE created_by = :creator ORDER BY created_at DESC",
                Map.of("creator", creatorId), mapper());
    }

    @Override
    public boolean deactivate(UUID id, UUID creatorId) {
        return jdbc.update("""
                UPDATE reports.report_schedules SET active = FALSE
                WHERE id = :id AND created_by = :creator AND active = TRUE
                """, Map.of("id", id, "creator", creatorId)) == 1;
    }

    @Override
    public List<ReportSchedule> findDue(Instant now, int limit) {
        return jdbc.query("""
                SELECT * FROM reports.report_schedules
                WHERE active = TRUE AND next_run_at <= :now
                ORDER BY next_run_at ASC LIMIT :limit
                """, new MapSqlParameterSource().addValue("now", timestamp(now)).addValue("limit", limit), mapper());
    }

    @Override
    public boolean claim(UUID id, Instant dueAt, Instant nextRunAt, Instant now) {
        return jdbc.update("""
                UPDATE reports.report_schedules
                SET next_run_at = :nextRun, last_run_at = :now, last_error = NULL
                WHERE id = :id AND active = TRUE AND next_run_at = :dueAt
                """, new MapSqlParameterSource().addValue("id", id).addValue("nextRun", timestamp(nextRunAt))
                .addValue("now", timestamp(now)).addValue("dueAt", timestamp(dueAt))) == 1;
    }

    @Override
    public void recordError(UUID id, String error) {
        String detail = error == null ? "Error no especificado" : error.substring(0, Math.min(error.length(), 500));
        jdbc.update("UPDATE reports.report_schedules SET last_error = :error WHERE id = :id",
                Map.of("id", id, "error", detail));
    }

    private RowMapper<ReportSchedule> mapper() {
        return (row, index) -> new ReportSchedule(
                row.getObject("id", UUID.class), ReportType.valueOf(row.getString("report_type")),
                new ReportFilter(localDate(row.getDate("date_from")), localDate(row.getDate("date_to")),
                        row.getString("campus_code"), row.getString("report_status")),
                ReportFormat.valueOf(row.getString("format")), row.getString("cron_expression"),
                row.getString("time_zone"), row.getString("recipient_email"),
                row.getObject("created_by", UUID.class), row.getBoolean("active"),
                row.getTimestamp("next_run_at").toInstant(), instant(row.getTimestamp("last_run_at")),
                row.getString("last_error"), row.getTimestamp("created_at").toInstant());
    }

    private static Date date(LocalDate value) {
        return value == null ? null : Date.valueOf(value);
    }

    private static LocalDate localDate(Date value) {
        return value == null ? null : value.toLocalDate();
    }

    private static Timestamp timestamp(Instant value) {
        return Timestamp.from(value);
    }

    private static Instant instant(Timestamp value) {
        return value == null ? null : value.toInstant();
    }
}
