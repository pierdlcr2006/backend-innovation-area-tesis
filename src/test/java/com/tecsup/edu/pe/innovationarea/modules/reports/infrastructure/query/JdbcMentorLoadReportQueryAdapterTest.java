package com.tecsup.edu.pe.innovationarea.modules.reports.infrastructure.query;

import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JdbcMentorLoadReportQueryAdapterTest {

    @Test
    void everyMetricIsScopedToAuthenticatedMentorAndUtcPeriod() {
        UUID mentorId = UUID.randomUUID();
        NamedParameterJdbcTemplate jdbc = mock(NamedParameterJdbcTemplate.class);
        when(jdbc.queryForObject(any(String.class), any(MapSqlParameterSource.class), any(Class.class)))
                .thenReturn(2L, 3L, 4L, 5L);
        var filter = new ReportFilter(LocalDate.parse("2026-10-01"), LocalDate.parse("2026-10-21"), null, null);

        var data = new JdbcMentorLoadReportQueryAdapter(jdbc).query(mentorId, filter);

        assertThat(data.assignedProjects()).isEqualTo(2);
        assertThat(data.sessions()).isEqualTo(3);
        assertThat(data.feedback()).isEqualTo(4);
        assertThat(data.evaluations()).isEqualTo(5);
        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<MapSqlParameterSource> parameters = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(jdbc, times(4)).queryForObject(sql.capture(), parameters.capture(), any(Class.class));
        assertThat(sql.getAllValues()).allSatisfy(query -> assertThat(query)
                .contains(":mentor", ">= :from", "< :toExclusive"));
        assertThat(parameters.getAllValues()).allSatisfy(params -> assertThat(params.getValue("mentor"))
                .isEqualTo(mentorId));
    }
}
