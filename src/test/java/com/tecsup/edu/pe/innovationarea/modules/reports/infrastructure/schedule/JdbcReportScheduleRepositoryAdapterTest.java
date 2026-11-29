package com.tecsup.edu.pe.innovationarea.modules.reports.infrastructure.schedule;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFormat;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportSchedule;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JdbcReportScheduleRepositoryAdapterTest {

    @Test
    void claimsDueScheduleOnceAndAllowsOnlyCreatorToDeactivate() {
        var source = new DriverManagerDataSource("jdbc:h2:mem:report_schedule_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        jdbc.execute("CREATE SCHEMA reports");
        jdbc.execute("""
                CREATE TABLE reports.report_schedules (
                    id UUID PRIMARY KEY, report_type VARCHAR(30), format VARCHAR(10), cron_expression VARCHAR(120),
                    time_zone VARCHAR(80), recipient_email VARCHAR(180), created_by UUID, date_from DATE, date_to DATE,
                    campus_code VARCHAR(40), report_status VARCHAR(40), active BOOLEAN, next_run_at TIMESTAMP,
                    last_run_at TIMESTAMP, last_error VARCHAR(500), created_at TIMESTAMP)
                """);
        var adapter = new JdbcReportScheduleRepositoryAdapter(new NamedParameterJdbcTemplate(source));
        UUID creator = UUID.randomUUID();
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        var schedule = new ReportSchedule(UUID.randomUUID(), ReportType.APPLICATIONS,
                new ReportFilter(null, null, "LIMA", null), ReportFormat.PDF, "0 0 8 * * MON", "America/Lima",
                "coord@tecsup.edu.pe", creator, true, now.minusSeconds(60), null, null, now.minusSeconds(3600));

        adapter.create(schedule);
        assertThat(adapter.findDue(now, 20)).hasSize(1);
        assertThat(adapter.claim(schedule.id(), schedule.nextRunAt(), now.plusSeconds(3600), now)).isTrue();
        assertThat(adapter.claim(schedule.id(), schedule.nextRunAt(), now.plusSeconds(7200), now)).isFalse();
        assertThat(adapter.findDue(now, 20)).isEmpty();
        assertThat(adapter.listByCreator(creator).getFirst().filter().campusCode()).isEqualTo("LIMA");
        assertThat(adapter.deactivate(schedule.id(), UUID.randomUUID())).isFalse();
        assertThat(adapter.deactivate(schedule.id(), creator)).isTrue();
    }
}
