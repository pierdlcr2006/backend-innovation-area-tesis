package com.tecsup.edu.pe.innovationarea.modules.reports.infrastructure.query;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out.ReportQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportBucket;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportData;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.ZoneOffset;

@Repository
public class JdbcReportQueryAdapter implements ReportQueryPort {

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcReportQueryAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public ReportData query(ReportType type, ReportFilter filter) {
        String category = switch (type) {
            case APPLICATIONS, CALLS -> "status";
            case PARTICIPATION -> "campus_code";
            case AI_AGENT -> "role";
            case MENTOR_LOAD -> throw new IllegalArgumentException("El reporte de mentor requiere identidad autenticada");
        };
        String count = type == ReportType.PARTICIPATION ? "COUNT(DISTINCT m.user_id)" : "COUNT(*)";
        String from = switch (type) {
            case APPLICATIONS -> "applications.project_applications a";
            case PARTICIPATION -> "applications.project_applications a JOIN applications.application_members m ON m.application_id = a.id";
            case CALLS -> "events.calls_for_applications a";
            case AI_AGENT -> "intelligence.chat_messages a JOIN intelligence.chat_sessions s ON s.id = a.session_id JOIN auth.users u ON u.id = s.user_id";
            case MENTOR_LOAD -> throw new IllegalArgumentException("El reporte de mentor requiere identidad autenticada");
        };
        String expression = type == ReportType.AI_AGENT ? "a.role" : "a." + category;
        StringBuilder sql = new StringBuilder("SELECT " + expression + " AS label, " + count + " AS total FROM " + from + " WHERE 1=1");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (filter.from() != null) {
            sql.append(" AND a.created_at >= :from");
            params.addValue("from", Timestamp.from(filter.from().atStartOfDay().toInstant(ZoneOffset.UTC)));
        }
        if (filter.to() != null) {
            sql.append(" AND a.created_at < :toExclusive");
            params.addValue("toExclusive", Timestamp.from(filter.to().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC)));
        }
        if (filter.campusCode() != null) {
            sql.append(type == ReportType.AI_AGENT ? " AND u.campus_code = :campus" : " AND a.campus_code = :campus");
            params.addValue("campus", filter.campusCode());
        }
        if (filter.status() != null) {
            sql.append(" AND a.status = :status");
            params.addValue("status", filter.status());
        }
        sql.append(" GROUP BY ").append(expression).append(" ORDER BY total DESC, label ASC");
        var buckets = jdbc.query(sql.toString(), params, (row, index) ->
                new ReportBucket(row.getString("label"), row.getLong("total")));
        return new ReportData(type, buckets, filter);
    }
}
