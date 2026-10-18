package com.tecsup.edu.pe.innovationarea.modules.reports.infrastructure.query;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportType;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class JdbcReportQueryAdapterTest {

    @Test
    void aggregatesAllFourReportsWithSharedDateFilters() {
        var source = new DriverManagerDataSource("jdbc:h2:mem:report_query_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
        JdbcTemplate jdbc = new JdbcTemplate(source);
        jdbc.execute("CREATE SCHEMA applications");
        jdbc.execute("CREATE SCHEMA events");
        jdbc.execute("CREATE SCHEMA intelligence");
        jdbc.execute("CREATE SCHEMA auth");
        jdbc.execute("CREATE TABLE applications.project_applications (id UUID, status VARCHAR(40), campus_code VARCHAR(40), applicant_user_id UUID, created_at TIMESTAMP)");
        jdbc.execute("CREATE TABLE applications.application_members (application_id UUID, user_id UUID, role VARCHAR(40))");
        jdbc.execute("CREATE TABLE events.calls_for_applications (status VARCHAR(40), created_at TIMESTAMP)");
        jdbc.execute("CREATE TABLE auth.users (id UUID, campus_code VARCHAR(40))");
        jdbc.execute("CREATE TABLE intelligence.chat_sessions (id UUID, user_id UUID)");
        jdbc.execute("CREATE TABLE intelligence.chat_messages (session_id UUID, role VARCHAR(30), created_at TIMESTAMP)");
        jdbc.execute("INSERT INTO applications.project_applications VALUES ('00000000-0000-0000-0000-000000000001', 'SUBMITTED', 'LIMA', '00000000-0000-0000-0000-000000000011', TIMESTAMP '2026-10-17 10:00:00')");
        jdbc.execute("INSERT INTO applications.project_applications VALUES ('00000000-0000-0000-0000-000000000002', 'ACCEPTED', 'LIMA', '00000000-0000-0000-0000-000000000011', TIMESTAMP '2026-10-17 10:00:00')");
        jdbc.execute("INSERT INTO applications.application_members VALUES ('00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000011', 'LEADER')");
        jdbc.execute("INSERT INTO applications.application_members VALUES ('00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000012', 'MEMBER')");
        jdbc.execute("INSERT INTO applications.application_members VALUES ('00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000011', 'LEADER')");
        jdbc.execute("INSERT INTO events.calls_for_applications VALUES ('OPEN', TIMESTAMP '2026-10-17 10:00:00')");
        jdbc.execute("INSERT INTO auth.users VALUES ('00000000-0000-0000-0000-000000000011', 'LIMA')");
        jdbc.execute("INSERT INTO intelligence.chat_sessions VALUES ('00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000011')");
        jdbc.execute("INSERT INTO intelligence.chat_messages VALUES ('00000000-0000-0000-0000-000000000021', 'USER', TIMESTAMP '2026-10-17 10:00:00')");
        jdbc.execute("INSERT INTO intelligence.chat_messages VALUES ('00000000-0000-0000-0000-000000000021', 'ASSISTANT', TIMESTAMP '2026-10-17 10:00:00')");
        var adapter = new JdbcReportQueryAdapter(new NamedParameterJdbcTemplate(source));
        var dates = new ReportFilter(LocalDate.parse("2026-10-01"), LocalDate.parse("2026-10-31"), null, null);

        assertThat(adapter.query(ReportType.APPLICATIONS, dates).total()).isEqualTo(2);
        assertThat(adapter.query(ReportType.PARTICIPATION, dates).total()).isEqualTo(2);
        assertThat(adapter.query(ReportType.CALLS, dates).total()).isEqualTo(1);
        assertThat(adapter.query(ReportType.AI_AGENT, dates).total()).isEqualTo(2);
        assertThat(adapter.query(ReportType.APPLICATIONS, new ReportFilter(dates.from(), dates.to(), "LIMA", "SUBMITTED")).total())
                .isEqualTo(1);
    }
}
