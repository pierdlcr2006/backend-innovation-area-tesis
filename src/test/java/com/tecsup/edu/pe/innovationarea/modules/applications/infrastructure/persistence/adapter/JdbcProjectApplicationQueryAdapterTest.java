package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.GetMyApplicationHistoryQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.GetMyReferralsQuery;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JdbcProjectApplicationQueryAdapterTest {

    @Test
    void historyAndReferralsUseValidWhitespaceAroundDynamicSqlWithAndWithoutStatus() {
        NamedParameterJdbcTemplate jdbc = mock(NamedParameterJdbcTemplate.class);
        when(jdbc.queryForObject(anyString(), any(SqlParameterSource.class), eq(Long.class))).thenReturn(0L);
        when(jdbc.query(anyString(), any(SqlParameterSource.class), any(RowMapper.class))).thenReturn(List.of());
        var adapter = new JdbcProjectApplicationQueryAdapter(jdbc);
        UUID applicant = UUID.randomUUID();
        UUID teacher = UUID.randomUUID();

        adapter.findHistoryByApplicantUserId(new GetMyApplicationHistoryQuery(applicant, null, 0, 20));
        adapter.findHistoryByApplicantUserId(new GetMyApplicationHistoryQuery(applicant, "SUBMITTED", 0, 20));
        adapter.findReferralsByTeacherUserId(new GetMyReferralsQuery(teacher, null, 0, 20));
        adapter.findReferralsByTeacherUserId(new GetMyReferralsQuery(teacher, "SUBMITTED", 0, 20));

        ArgumentCaptor<String> countSql = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> listSql = ArgumentCaptor.forClass(String.class);
        verify(jdbc, times(4)).queryForObject(countSql.capture(), any(SqlParameterSource.class), eq(Long.class));
        verify(jdbc, times(4)).query(listSql.capture(), any(SqlParameterSource.class), any(RowMapper.class));

        for (String sql : List.of(countSql.getAllValues().get(0), countSql.getAllValues().get(1),
                listSql.getAllValues().get(0), listSql.getAllValues().get(1))) {
            assertThat(sql).containsPattern("\\bWHERE\\s+app\\.applicant_user_id\\s*=");
            assertThat(sql).doesNotContain("WHEREapp");
        }
        for (String sql : List.of(countSql.getAllValues().get(2), countSql.getAllValues().get(3),
                listSql.getAllValues().get(2), listSql.getAllValues().get(3))) {
            assertThat(sql).containsPattern("\\bWHERE\\s+app\\.origin_type\\s*=");
            assertThat(sql).contains("app.teacher_referrer_user_id = :ownerUserId");
            assertThat(sql).doesNotContain("WHEREapp");
        }
        for (int index : List.of(1, 3)) {
            assertThat(countSql.getAllValues().get(index)).contains("AND app.status = :status");
            assertThat(listSql.getAllValues().get(index)).contains("AND app.status = :status");
        }
        for (String sql : listSql.getAllValues()) {
            assertThat(sql).containsPattern("(?s)\\bapp\\.(?:applicant_user_id|teacher_referrer_user_id).*?\\s+ORDER BY");
        }
    }
}
